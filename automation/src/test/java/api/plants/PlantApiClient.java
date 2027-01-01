package api.plants;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static utils.plants.PlantStoreConfig.*;

public final class PlantApiClient {
    private static final String CATALOG = "/api/client/public/plants";

    RequestSpecification request(String token) {
        RequestSpecification request = given().baseUri(BASE_URL).accept(ContentType.JSON);
        if (token != null) request.auth().oauth2(token);
        return request;
    }

    public String tokenFor(String role) {
        return switch (role) {
            case "Guest" -> null;
            case "Client" -> login("/api/client/public/auth/login", CLIENT_USER, CLIENT_PASSWORD, "CLIENT");
            case "Admin" -> login("/api/admin/auth/login", ADMIN_USER, ADMIN_PASSWORD, "ADMIN");
            default -> throw new IllegalArgumentException("Unknown role " + role);
        };
    }

    private String login(String path, String username, String password, String expectedRole) {
        Response response = request(null).contentType(ContentType.JSON)
                .body(Map.of("username", username, "password", password)).post(path);
        response.then().statusCode(200);
        String role = response.jsonPath().getString("data.user.role");
        if (!expectedRole.equals(role)) {
            throw new AssertionError("Expected login role " + expectedRole + " but received " + role);
        }
        String token = response.jsonPath().getString("data.token");
        if (!response.jsonPath().getBoolean("success") || token == null || token.isBlank()) {
            throw new AssertionError("Plant Store login did not return a valid session");
        }
        return token;
    }

    public Response catalog(Map<String, String> query, String token) {
        return request(token).queryParams(query).get(CATALOG);
    }

    public Response categories() {
        return request(null).get("/api/client/public/categories");
    }

    public Response details(int id, String token) {
        return request(token).get(CATALOG + "/{id}", id);
    }

    public Response postCatalog(String json) {
        return request(null).contentType(ContentType.JSON).body(json).post(CATALOG);
    }
}
