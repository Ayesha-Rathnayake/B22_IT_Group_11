package utils.users;

import api.users.UserManagementApiClient;
import io.restassured.response.Response;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static utils.plants.PlantStoreConfig.BASE_URL;

public class UserPaginationFixture {

    private final UserManagementApiClient apiClient =
            new UserManagementApiClient();

    private final List<String> temporaryUsers =
            new ArrayList<>();

    public List<String> createPaginationUsers() throws Exception {

        String host = URI.create(BASE_URL).getHost();

        assertTrue(
                "Use a local test application only",
                "localhost".equals(host)
                        || "127.0.0.1".equals(host)
        );

        assertEquals(
                "Exactly one Client must exist before testing",
                "user",
                executeSql(
                        "SELECT username FROM users WHERE role='CLIENT';"
                )
        );

        String uniqueCode = UUID.randomUUID()
                .toString().substring(0, 6);

        for (int i = 1; i <= 10; i++) {

            String username =
                    "qa224140g_" + uniqueCode + i;

            String email = username + "@example.com";

            assertEquals(
                    "Temporary account must not already exist",
                    "0",
                    executeSql(
                            "SELECT COUNT(*) FROM users WHERE username='"
                                    + username + "' OR email='" + email + "';"
                    )
            );

            temporaryUsers.add(username);

            Response response = apiClient.registerClient(
                    username,
                    "Pagination Client " + i,
                    email,
                    "TestUser@123"
            );

            assertEquals(
                    "Registration failed for " + username,
                    201,
                    response.statusCode()
            );

            System.out.println(
                    "Temporary Client created: " + username
            );
        }

        assertEquals(
                "11",
                executeSql(
                        "SELECT COUNT(*) FROM users WHERE role='CLIENT';"
                )
        );

        List<String> expectedUsers =
                new ArrayList<>(temporaryUsers);

        expectedUsers.add("user");

        return expectedUsers;
    }

    public void cleanup() throws Exception {

        for (String username : temporaryUsers) {

            executeSql(
                    "DELETE FROM users WHERE role='CLIENT'"
                            + " AND username='" + username + "'"
                            + " AND email='" + username
                            + "@example.com';"
            );

            System.out.println(
                    "Temporary Client cleaned up: " + username
            );
        }

        temporaryUsers.clear();
    }

    private String executeSql(String sql) throws Exception {

        String password = System.getenv("QA_DB_PASSWORD");

        if (password == null || password.isBlank()) {

            throw new IllegalStateException(
                    "QA_DB_PASSWORD must be configured"
            );
        }

        ProcessBuilder builder = new ProcessBuilder(
                System.getenv().getOrDefault(
                        "QA_MYSQL_BIN", "mysql"
                ),
                "--no-defaults",
                "--socket=" + System.getenv().getOrDefault(
                        "QA_MYSQL_SOCKET", "/tmp/mysql.sock"
                ),
                "-u", "qa_user",
                "--batch",
                "--skip-column-names",
                System.getenv().getOrDefault("QA_DB_NAME", "qa_training_app"),
                "-e", sql
        );

        builder.environment().put("MYSQL_PWD", password);

        String libraryPath =
                System.getenv("QA_MYSQL_LIBRARY_PATH");

        if (libraryPath != null) {

            builder.environment().put(
                    "DYLD_LIBRARY_PATH", libraryPath
            );
        }

        builder.redirectErrorStream(true);

        Process process = builder.start();

        if (!process.waitFor(30, TimeUnit.SECONDS)) {

            process.destroyForcibly();

            throw new IllegalStateException(
                    "MySQL command timed out"
            );
        }

        String output = new String(
                process.getInputStream().readAllBytes(),
                StandardCharsets.UTF_8
        ).trim();

        if (process.exitValue() != 0) {

            throw new IllegalStateException(
                    "MySQL command failed: " + output
            );
        }

        return output;
    }
}