#!/usr/bin/env bash
# Run the training app and MySQL on private loopback endpoints.
set -euo pipefail

if [[ $# -ne 2 || ( "$1" != all && "$1" != catalog ) || ! -f "$2" ]]; then
    echo "Usage: $0 {all|catalog} /path/to/qa-training-app.jar" >&2
    exit 2
fi
suite=$1
jar="$(cd "$(dirname "$2")" && pwd)/$(basename "$2")"
cd "$(dirname "$0")"
maven=${MVN:-mvn}
if [[ -z "${JAVA_HOME:-}" && -d /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home ]]; then
    export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
fi
if [[ -n "${JAVA_HOME:-}" ]]; then export PATH="$JAVA_HOME/bin:$PATH"; fi
for tool in java mysqld mysql openssl curl "$maven"; do
    command -v "$tool" >/dev/null || { echo "Missing executable: $tool" >&2; exit 2; }
done

umask 077
work=$(mktemp -d /tmp/qa-suite.XXXXXXXX)
cleanup() {
    for pid in "${app_pid:-}" "${db_pid:-}"; do
        if [[ -n "$pid" ]]; then
            kill -TERM "$pid" 2>/dev/null || true
            wait "$pid" 2>/dev/null || true
        fi
    done
    rm -rf -- "$work"
}
trap cleanup EXIT
trap 'exit 130' INT TERM

# Only this new server reads the initialization file. It never opens the user's MySQL data.
port=${CATALOG_DB_PORT:-33891}
if [[ ! "$port" =~ ^[1-9][0-9]{0,4}$ ]] || ((port > 65535)); then
    echo "Invalid MySQL port: $port" >&2
    exit 2
fi
password=$(openssl rand -hex 24)
cat > "$work/init.sql" <<SQL
ALTER USER 'root'@'localhost' IDENTIFIED BY '$(openssl rand -hex 24)';
CREATE DATABASE qa_training_app_test;
CREATE USER 'qa_user'@'localhost' IDENTIFIED BY '$password';
GRANT ALL ON qa_training_app_test.* TO 'qa_user'@'localhost';
SQL
mysqld --no-defaults --initialize-insecure --datadir="$work/data" --log-error="$work/init.log"
mysqld --no-defaults --datadir="$work/data" --socket="$work/mysql.sock" --mysqlx=OFF \
    --bind-address=127.0.0.1 --port="$port" --init-file="$work/init.sql" \
    --log-error="$work/db.log" --pid-file="$work/mysql.pid" &
db_pid=$!

test_database() {
    MYSQL_PWD="$password" mysql --no-defaults --socket="$work/mysql.sock" --protocol=SOCKET -uqa_user qa_training_app_test "$@"
}

for ((i=0; i<60; i++)); do
    if test_database </dev/null 2>/dev/null; then break; fi
    if ! kill -0 "$db_pid" 2>/dev/null; then tail "$work/db.log" >&2; exit 1; fi
    sleep 1
done
test_database </dev/null

export QA_DB_NAME=qa_training_app_test QA_DB_USER=qa_user QA_DB_PASSWORD="$password"
export QA_MYSQL_SOCKET="$work/mysql.sock" QA_MYSQL_BIN="$(command -v mysql)"
export QA_DB_URL="jdbc:mysql://127.0.0.1:$port/$QA_DB_NAME?serverTimezone=UTC&allowPublicKeyRetrieval=true"
# Require the TCP listener to be the very same server as the private socket.
uuid=$(test_database -N -e "SELECT @@server_uuid")
tcp_uuid=$(MYSQL_PWD="$password" mysql --no-defaults --protocol=TCP -h127.0.0.1 -P"$port" -uqa_user "$QA_DB_NAME" -N -e "SELECT @@server_uuid")
[[ -n "$uuid" && "$uuid" == "$tcp_uuid" ]] || exit 1

# Start from an empty working directory, away from any external application.yml.
(
    cd "$work"
    export DB_URL="$QA_DB_URL"
    export DB_USERNAME=qa_user DB_PASSWORD="$password"
    JWT_SECRET=$(openssl rand -hex 48)
    export JWT_SECRET
    exec java -jar "$jar" --spring.datasource.url="$DB_URL" --spring.datasource.username=qa_user --server.address=127.0.0.1 --server.port=0
) > "$work/app.log" 2>&1 &
app_pid=$!

for ((i=0; i<60; i++)); do
    if ! kill -0 "$app_pid" 2>/dev/null; then tail "$work/app.log" >&2; exit 1; fi
    app_port=$(sed -nE 's/.*Tomcat started on port ([0-9]+).*/\1/p' "$work/app.log" | tail -1)
    if [[ -n "$app_port" ]] && curl -fs "http://127.0.0.1:$app_port/api/health" >/dev/null; then
        export QA_BASE_URL="http://127.0.0.1:$app_port" CATEGORY_API_BASE_URL="http://127.0.0.1:$app_port"
        echo "Isolated $QA_DB_NAME on port $port, training app at $QA_BASE_URL"
        if [[ "$suite" == catalog ]]; then
            test_database < src/test/resources/testdata/225081H/plant-catalog.sql
            "$maven" test "-Dqa.baseUrl=$QA_BASE_URL" "-Dcucumber.filter.tags=@225081H"
        else
            test_database -e "CREATE TABLE qa_seed_users AS SELECT * FROM users"
            export QA_ISOLATED_SERVER_UUID="$uuid"
            unset CATEGORY_ADMIN_USERNAME CATEGORY_ADMIN_PASSWORD QA_CLIENT_USER QA_CLIENT_PASSWORD QA_ADMIN_USER QA_ADMIN_PASSWORD
            "$maven" -B test "-Dqa.baseUrl=$QA_BASE_URL" -Dqa.sales.allowWrites=true
        fi
        exit 0
    fi
    sleep 1
done
echo "Timed out waiting for the training app" >&2
tail "$work/app.log" >&2
exit 1
