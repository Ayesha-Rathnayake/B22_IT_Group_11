#!/usr/bin/env bash
# Start a disposable copy of the training app so the purchase case can be repeated.
set -euo pipefail

if [[ $# -ne 1 || ! -f "$1" ]]; then
    echo "Usage: $0 /path/to/qa-training-app.jar" >&2
    exit 2
fi
jar="$(cd "$(dirname "$1")" && pwd)/$(basename "$1")"
cd "$(dirname "$0")"
maven=${MVN:-mvn}
for tool in java mysqld mysql openssl curl "$maven"; do
    command -v "$tool" >/dev/null || { echo "Missing executable: $tool" >&2; exit 2; }
done

umask 077
work=$(mktemp -d /tmp/plant-catalog.XXXXXXXX)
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
password=$(openssl rand -hex 24)
printf "ALTER USER 'root'@'localhost' IDENTIFIED BY '%s';\nCREATE DATABASE plant_catalog_test;\n" \
    "$password" > "$work/init.sql"
mysqld --no-defaults --initialize-insecure --datadir="$work/data" --log-error="$work/init.log"
mysqld --no-defaults --datadir="$work/data" --socket="$work/mysql.sock" --mysqlx=OFF \
    --bind-address=127.0.0.1 --port="$port" --init-file="$work/init.sql" \
    --log-error="$work/db.log" --pid-file="$work/mysql.pid" &
db_pid=$!

test_database() {
    MYSQL_PWD="$password" mysql --no-defaults --socket="$work/mysql.sock" -uroot plant_catalog_test
}

for ((i=0; i<60; i++)); do
    if test_database </dev/null 2>/dev/null; then break; fi
    if ! kill -0 "$db_pid" 2>/dev/null; then tail "$work/db.log" >&2; exit 1; fi
    sleep 1
done
test_database </dev/null

# Start from an empty working directory, away from any external application.yml.
(
    cd "$work"
    export DB_URL="jdbc:mysql://127.0.0.1:$port/plant_catalog_test?serverTimezone=UTC&allowPublicKeyRetrieval=true"
    export DB_USERNAME=root DB_PASSWORD="$password"
    JWT_SECRET=$(openssl rand -hex 48)
    export JWT_SECRET
    exec java -jar "$jar" --server.address=127.0.0.1 --server.port=0
) > "$work/app.log" 2>&1 &
app_pid=$!

for ((i=0; i<60; i++)); do
    if ! kill -0 "$app_pid" 2>/dev/null; then tail "$work/app.log" >&2; exit 1; fi
    app_port=$(sed -nE 's/.*Tomcat started on port ([0-9]+).*/\1/p' "$work/app.log" | tail -1)
    if [[ -n "$app_port" ]] && curl -fs "http://127.0.0.1:$app_port/api/health" >/dev/null; then
        test_database < src/test/resources/testdata/225081H/plant-catalog.sql
        "$maven" test "-Dqa.baseUrl=http://127.0.0.1:$app_port" "-Dcucumber.filter.tags=@225081H"
        exit 0
    fi
    sleep 1
done
echo "Timed out waiting for the training app" >&2
tail "$work/app.log" >&2
exit 1
