package hooks;

import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import utils.clients.ClientDatabaseUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Statement;
import java.sql.SQLException;

/** Only the disposable runner supplies a server UUID and a snapshot of the app's seed users. */
public class IsolatedDatabase {
    @Before(order = Integer.MIN_VALUE)
    public void reset(Scenario scenario) throws Exception {
        String uuid = System.getenv("QA_ISOLATED_SERVER_UUID");
        if (uuid == null) return;

        try (var db = ClientDatabaseUtils.getConnection(); var sql = db.createStatement()) {
            try (var result = sql.executeQuery("SELECT @@server_uuid, DATABASE(), COUNT(*) FROM qa_seed_users")) {
                if (!result.next() || !uuid.equals(result.getString(1))
                        || !"qa_training_app_test".equals(result.getString(2)) || result.getInt(3) < 2) {
                    throw new IllegalStateException("Refusing to reset an unverified database");
                }
            }
            db.setAutoCommit(false);
            try {
                sql.executeUpdate("DELETE FROM sales");
                sql.executeUpdate("DELETE FROM plants");
                sql.executeUpdate("DELETE FROM categories WHERE parent_id IS NOT NULL");
                sql.executeUpdate("DELETE FROM categories");
                sql.executeUpdate("DELETE FROM revoked_tokens");
                sql.executeUpdate("DELETE FROM users");
                sql.executeUpdate("INSERT INTO users SELECT * FROM qa_seed_users");

                var tags = scenario.getSourceTagNames();
                if (tags.contains("@225081H") || tags.contains("@225094B") || tags.contains("@PUR-API-009")) {
                    seed(sql, "225081H/plant-catalog.sql");
                }
                if (tags.contains("@225094B")) seed(sql, "plant-management.sql");
                if (tags.contains("@PUR-API-009")) seed(sql, "purchase-history.sql");
                // The add form waits for at least one available parent besides the blank option.
                if (tags.contains("@CAT-UI-007") || tags.contains("@CAT-UI-009") || tags.contains("@CAT-UI-010")) {
                    sql.executeUpdate("INSERT INTO categories (name, created_at) VALUES ('Indoor', UTC_TIMESTAMP())");
                }
                db.commit();
            } catch (Exception failure) {
                db.rollback();
                throw failure;
            }
        }
    }

    // These fixture files contain simple INSERTs and UPDATEs. The hook owns the transaction.
    private void seed(Statement sql, String file) throws IOException, SQLException {
        String script = Files.readString(Path.of("src/test/resources/testdata", file))
                .replaceAll("(?m)^--.*$", "");
        for (String part : script.split(";")) {
            String query = part.trim();
            if (!query.isEmpty() && !query.equals("START TRANSACTION") && !query.equals("COMMIT")) {
                sql.executeUpdate(query);
            }
        }
    }
}
