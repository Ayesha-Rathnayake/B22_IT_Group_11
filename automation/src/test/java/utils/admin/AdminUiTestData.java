package utils.admin;

import api.users.UserManagementApiClient;
import io.restassured.response.Response;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static utils.plants.PlantStoreConfig.BASE_URL;

public class AdminUiTestData {

    private final Deque<String> cleanupQueries =
            new ArrayDeque<>();

    private final UserManagementApiClient apiClient =
            new UserManagementApiClient();

    private long seedUserId;

    // =====================================================
    // EXECUTE LOCAL MYSQL COMMAND
    // =====================================================

    private String executeSql(String sql) throws Exception {

        String host = URI.create(BASE_URL).getHost();

        assertTrue(
                "Use a local test application only",
                "localhost".equals(host)
                        || "127.0.0.1".equals(host)
        );

        String password = System.getenv("QA_DB_PASSWORD");

        assertTrue(
                "Configure QA_DB_PASSWORD first",
                password != null && !password.isBlank()
        );

        ProcessBuilder builder = new ProcessBuilder(
                System.getenv().getOrDefault(
                        "QA_MYSQL_BIN", "mysql"
                ),
                "--no-defaults",
                "--protocol=SOCKET",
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

    // =====================================================
    // VERIFY INITIAL TEST DATA
    // =====================================================

    private void requireSeedUser() throws Exception {

        assertEquals(
                "Exactly one active seeded Client must exist",
                "user\tACTIVE",
                executeSql(
                        "SELECT username,status FROM users "
                                + "WHERE role='CLIENT'"
                )
        );

        seedUserId = Long.parseLong(
                executeSql(
                        "SELECT id FROM users "
                                + "WHERE role='CLIENT' "
                                + "AND username='user'"
                )
        );
    }

    // =====================================================
    // TEMPORARILY UPDATE SEEDED CLIENT
    // =====================================================

    private void changeSeedUser(
            String field, String value) throws Exception {

        String original = executeSql(
                "SELECT HEX(CAST(" + field + " AS CHAR)) "
                        + "FROM users WHERE id=" + seedUserId
        );

        assertTrue(
                original.matches("[0-9A-Fa-f]+")
        );

        cleanupQueries.push(
                "UPDATE users SET " + field
                        + "=CONVERT(UNHEX('" + original
                        + "') USING utf8mb4)"
                        + " WHERE id=" + seedUserId
                        + " AND role='CLIENT'"
        );

        executeSql(
                "UPDATE users SET " + field
                        + "='" + value + "'"
                        + " WHERE id=" + seedUserId
                        + " AND role='CLIENT'"
        );
    }

    // =====================================================
    // CREATE TEMPORARY CLIENT
    // =====================================================

    private long createClient(
            String username,
            String email,
            String status,
            String date) throws Exception {

        assertEquals(
                "Temporary account already exists",
                "0",
                executeSql(
                        "SELECT COUNT(*) FROM users "
                                + "WHERE username='" + username
                                + "' OR email='" + email + "'"
                )
        );

        cleanupQueries.push(
                "DELETE FROM users WHERE role='CLIENT'"
                        + " AND username='" + username + "'"
                        + " AND email='" + email + "'"
        );

        Response response = apiClient.registerClient(
                username,
                "Fixture " + username,
                email,
                "TestUser@123"
        );

        assertEquals(
                "Client registration failed",
                201,
                response.statusCode()
        );

        long id = Long.parseLong(
                executeSql(
                        "SELECT id FROM users "
                                + "WHERE role='CLIENT' "
                                + "AND username='" + username
                                + "' AND email='" + email + "'"
                )
        );

        if (!"ACTIVE".equals(status)) {

            executeSql(
                    "UPDATE users SET status='" + status
                            + "' WHERE id=" + id
            );
        }

        if (date != null) {

            executeSql(
                    "UPDATE users SET created_at='" + date
                            + "' WHERE id=" + id
            );
        }

        return id;
    }

    // =====================================================
    // VERIFY EMPTY INVENTORY
    // =====================================================

    private void requireEmptyInventory() throws Exception {

        for (String table : new String[]{
                "sales", "plants", "categories"
        }) {

            assertEquals(
                    "Test database must have an empty " + table
                            + " table",
                    "0",
                    executeSql(
                            "SELECT COUNT(*) FROM " + table
                    )
            );
        }
    }

    // =====================================================
    // INSERT TEMPORARY DATABASE RECORD
    // =====================================================

    private long insertRecord(
            String table, String sql) throws Exception {

        long id = Long.parseLong(
                executeSql(
                        sql + "; SELECT LAST_INSERT_ID();"
                )
        );

        assertTrue(
                "Invalid inserted record ID",
                id > 0
        );

        cleanupQueries.push(
                "DELETE FROM " + table + " WHERE id=" + id
        );

        return id;
    }

    // =====================================================
    // CATEGORY TEST DATA
    // =====================================================

    private long createCategory(
            String name, Long parentId) throws Exception {

        return insertRecord(
                "categories",
                "INSERT INTO categories"
                        + "(name,parent_id,created_at) VALUES ('"
                        + name + "',"
                        + (parentId == null ? "NULL" : parentId)
                        + ",UTC_TIMESTAMP(6))"
        );
    }

    // =====================================================
    // PLANT TEST DATA
    // =====================================================

    private long createPlant(
            String name,
            long categoryId,
            String price,
            int quantity) throws Exception {

        return insertRecord(
                "plants",
                "INSERT INTO plants"
                        + "(name,category_id,price,quantity,created_at)"
                        + " VALUES ('" + name + "',"
                        + categoryId + ","
                        + price + ","
                        + quantity + ",UTC_TIMESTAMP(6))"
        );
    }

    // =====================================================
    // SALES TEST DATA
    // =====================================================

    private void createSale(
            long plantId,
            Long customerId,
            String price) throws Exception {

        insertRecord(
                "sales",
                "INSERT INTO sales"
                        + "(plant_id,customer_id,quantity,"
                        + "unit_price,total_price,sold_at)"
                        + " VALUES ("
                        + plantId + ","
                        + (customerId == null ? "NULL" : customerId)
                        + ",1,"
                        + price + ","
                        + price + ",UTC_TIMESTAMP(6))"
        );
    }

    // =====================================================
    // PREPARE TEST DATA BY TEST CASE ID
    // =====================================================

    public void prepare(String testId) throws Exception {

        requireSeedUser();

        switch (testId) {

            case "UM-UI-003" -> {

                changeSeedUser(
                        "email", "client01@example.com"
                );

                createClient(
                        "customer01",
                        "client02@example.com",
                        "ACTIVE",
                        null
                );
            }

            case "UM-UI-004" -> {

                changeSeedUser(
                        "email", "user@qatraining.local"
                );

                createClient(
                        "customer01",
                        "customer01@example.com",
                        "ACTIVE",
                        null
                );
            }

            case "UM-UI-005" -> {
                // Existing seeded Client is sufficient.
            }

            case "UM-UI-006", "UM-UI-007" -> {

                createClient(
                        "customer01",
                        "customer01@example.com",
                        "INACTIVE",
                        null
                );
            }

            case "UM-UI-008" -> {

                changeSeedUser("username", "charlie");

                createClient(
                        "alice",
                        "alice@example.com",
                        "ACTIVE",
                        null
                );

                createClient(
                        "bobby",
                        "bobby@example.com",
                        "ACTIVE",
                        null
                );
            }

            case "UM-UI-009" -> {

                changeSeedUser("username", "charlie");

                changeSeedUser(
                        "created_at",
                        "2026-11-21 00:00:00"
                );

                createClient(
                        "alice",
                        "alice@example.com",
                        "ACTIVE",
                        "2026-11-20 00:00:00"
                );

                createClient(
                        "bobby",
                        "bobby@example.com",
                        "ACTIVE",
                        "2026-11-22 00:00:00"
                );
            }

            case "UM-UI-010", "UM-UI-011" ->
                    changeSeedUser("status", "ACTIVE");

            case "UM-UI-012" ->
                    changeSeedUser("status", "INACTIVE");

            case "AD-UI-013" -> {

                requireEmptyInventory();

                long indoor = createCategory("Indoor", null);
                long outdoor = createCategory("Outdoor", null);

                createCategory("Succulents", indoor);
                createCategory("Ferns", indoor);
                createCategory("Flowers", outdoor);
            }

            case "AD-UI-014" -> {

                requireEmptyInventory();

                long main = createCategory("Indoor", null);
                long sub = createCategory("Ferns", main);

                createPlant("Aloe Vera", sub, "50.00", 0);
                createPlant("Rose", sub, "50.00", 1);
                createPlant("Fern", sub, "50.00", 4);
                createPlant("Cactus", sub, "50.00", 5);
                createPlant("Orchid", sub, "50.00", 6);
            }

            case "AD-UI-015" -> {

                requireEmptyInventory();

                long main = createCategory("Indoor", null);
                long sub = createCategory("Ferns", main);

                long first = createPlant(
                        "Sale Plant A", sub, "500.00", 9
                );

                long second = createPlant(
                        "Sale Plant B", sub, "750.50", 9
                );

                long third = createPlant(
                        "Sale Plant C", sub, "250.00", 9
                );

                createSale(first, null, "500.00");
                createSale(second, seedUserId, "750.50");
                createSale(third, null, "250.00");
            }

            case "AD-UI-016" -> {
                // No additional records required.
            }

            default -> throw new IllegalArgumentException(
                    "Unknown test case: " + testId
            );
        }

        System.out.println(
                "Test data prepared successfully: " + testId
        );
    }

    // =====================================================
    // AUTOMATIC TEST DATA CLEANUP
    // =====================================================

    public void cleanup() throws Exception {

        Exception failure = null;

        while (!cleanupQueries.isEmpty()) {

            try {

                executeSql(cleanupQueries.pop());

            } catch (Exception error) {

                if (failure == null) {
                    failure = error;
                } else {
                    failure.addSuppressed(error);
                }
            }
        }

        if (failure != null) {
            throw failure;
        }

        if (seedUserId > 0) {

            assertEquals(
                    "Seed Client must be restored",
                    "user\tACTIVE",
                    executeSql(
                            "SELECT username,status FROM users "
                                    + "WHERE role='CLIENT'"
                    )
            );

            System.out.println(
                    "Temporary data removed and seed Client restored"
            );
        }
    }
}