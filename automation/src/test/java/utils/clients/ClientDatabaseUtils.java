
package utils.clients;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public final class ClientDatabaseUtils {

    private ClientDatabaseUtils() {
    }

    private static String requiredEnv(String name) {

        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Missing environment variable: " + name
            );
        }

        return value;
    }

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                requiredEnv("QA_DB_URL"),
                requiredEnv("QA_DB_USER"),
                requiredEnv("QA_DB_PASSWORD")
        );
    }

    public static int getClientId(String username)
            throws SQLException {

        String sql = """
                SELECT id
                FROM users
                WHERE username = ?
                AND role = 'CLIENT'
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("id");
                }

                throw new IllegalStateException(
                        "Client not found: " + username
                );
            }
        }
    }

    public static Set<Long> getPurchaseIdsForClient(int clientId)
            throws SQLException {

        String sql = """
                SELECT id
                FROM sales
                WHERE customer_id = ?
                """;

        Set<Long> purchaseIds = new HashSet<>();

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, clientId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    purchaseIds.add(result.getLong("id"));
                }
            }
        }

        return purchaseIds;
    }

    public static int countPurchasesForPlant(int plantId)
            throws SQLException {

        String sql = """
                SELECT COUNT(*) AS total
                FROM sales
                WHERE plant_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, plantId);

            try (ResultSet result = statement.executeQuery()) {

                result.next();

                return result.getInt("total");
            }
        }
    }

    public static int getPlantStock(int plantId)
            throws SQLException {

        String sql = """
                SELECT quantity
                FROM plants
                WHERE id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, plantId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("quantity");
                }

                throw new IllegalStateException(
                        "Plant not found: " + plantId
                );
            }
        }
    }
}
