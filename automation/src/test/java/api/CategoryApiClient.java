package api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

public final class CategoryApiClient {
    private static final String LOGIN_PATH = "/api/admin/auth/login";
    private static final String CATEGORY_LIST_PATH = "/api/admin/categories";
    private static final String BASE_URL_ENV = "CATEGORY_API_BASE_URL";
    private static final String ADMIN_USERNAME_ENV = "CATEGORY_ADMIN_USERNAME";
    private static final String ADMIN_PASSWORD_ENV = "CATEGORY_ADMIN_PASSWORD";

    private final String baseUrl;
    private final String adminUsername;
    private final String adminPassword;

    public CategoryApiClient() {
        baseUrl = requiredEnvironmentVariable(BASE_URL_ENV);
        adminUsername = requiredEnvironmentVariable(ADMIN_USERNAME_ENV);
        adminPassword = requiredEnvironmentVariable(ADMIN_PASSWORD_ENV);
    }

    public String loginAsAdmin() {
        Response response = RestAssured.given()
                .baseUri(baseUrl)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(Map.of("username", adminUsername, "password", adminPassword))
                .post(LOGIN_PATH);

        int statusCode = response.statusCode();
        if (statusCode != 200) {
            throw new IllegalStateException("Admin login failed with HTTP status " + statusCode + ".");
        }

        Boolean success = response.jsonPath().getObject("success", Boolean.class);
        if (!Boolean.TRUE.equals(success)) {
            throw new IllegalStateException("Admin login response did not indicate success.");
        }

        String role = response.jsonPath().getString("data.user.role");
        if (!"ADMIN".equals(role)) {
            throw new IllegalStateException("Admin login response did not contain the ADMIN role.");
        }

        String token = response.jsonPath().getString("data.token");
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Admin login response did not contain a token.");
        }

        return token;
    }

    public Response getCategoryList() {
        String token = loginAsAdmin();

        return RestAssured.given()
                .baseUri(baseUrl)
                .header("Authorization", "Bearer " + token)
                .accept(ContentType.JSON)
                .get(CATEGORY_LIST_PATH);
    }

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Required environment variable is not set: " + name);
        }
        return value;
    }
}
