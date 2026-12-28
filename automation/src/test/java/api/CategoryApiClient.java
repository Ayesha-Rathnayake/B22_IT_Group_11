package api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.LinkedHashMap;
import java.util.Map;

import static utils.plants.PlantStoreConfig.ADMIN_PASSWORD;
import static utils.plants.PlantStoreConfig.ADMIN_USER;
import static utils.plants.PlantStoreConfig.BASE_URL;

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
        baseUrl = environmentOrDefault(BASE_URL_ENV, BASE_URL);
        adminUsername = environmentOrDefault(ADMIN_USERNAME_ENV, ADMIN_USER);
        adminPassword = environmentOrDefault(ADMIN_PASSWORD_ENV, ADMIN_PASSWORD);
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
        return getCategoryList(Map.of());
    }

    public Response getCategoryList(Map<String, ?> query) {
        return RestAssured.given()
                .baseUri(baseUrl)
                .header("Authorization", "Bearer " + loginAsAdmin())
                .accept(ContentType.JSON)
                .queryParams(query)
                .get(CATEGORY_LIST_PATH);
    }

    public Response createCategory(String name, Long parentId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        return adminRequest().contentType(ContentType.JSON).body(body).post(CATEGORY_LIST_PATH);
    }

    public Response createCategoryBody(Map<String, Object> body) {
        return adminRequest().contentType(ContentType.JSON).body(body).post(CATEGORY_LIST_PATH);
    }

    public Response deleteCategory(long id) {
        return adminRequest().delete(CATEGORY_LIST_PATH + "/{id}", id);
    }

    public Response updateCategory(long id, String name, Long parentId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        return adminRequest().contentType(ContentType.JSON).body(body)
                .put(CATEGORY_LIST_PATH + "/{id}", id);
    }

    public Response createCategoryAsClient(String name, Long parentId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        return RestAssured.given()
                .baseUri(baseUrl)
                .header("Authorization", "Bearer " + clientToken())
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .body(body)
                .post(CATEGORY_LIST_PATH);
    }

    private RequestSpecification adminRequest() {
        return RestAssured.given()
                .baseUri(baseUrl)
                .header("Authorization", "Bearer " + loginAsAdmin())
                .accept(ContentType.JSON);
    }

    public String clientToken() {
        return new api.plants.PlantApiClient().tokenFor("Client");
    }

    private static String environmentOrDefault(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
