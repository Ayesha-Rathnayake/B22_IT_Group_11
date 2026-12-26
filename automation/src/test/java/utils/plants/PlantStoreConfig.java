package utils.plants;

public final class PlantStoreConfig {
    public static final String BASE_URL = System.getProperty("qa.baseUrl",
            System.getenv().getOrDefault("QA_BASE_URL", "http://localhost:8080")).replaceAll("/+$", "");
    public static final String CLIENT_USER = System.getenv().getOrDefault("QA_CLIENT_USER", "user");
    public static final String CLIENT_PASSWORD = System.getenv().getOrDefault("QA_CLIENT_PASSWORD", "User@123");
    public static final String ADMIN_USER = System.getenv().getOrDefault("QA_ADMIN_USER", "admin");
    public static final String ADMIN_PASSWORD = System.getenv().getOrDefault("QA_ADMIN_PASSWORD", "Admin@123");

    private PlantStoreConfig() {}
}
