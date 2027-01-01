package api.clients;

import api.plants.PlantApiClient;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static utils.plants.PlantStoreConfig.BASE_URL;

public class ClientAuthApiClient {

    private static final String REGISTER_ENDPOINT =
            "/api/client/public/auth/register";

    private static final String LOGIN_ENDPOINT =
            "/api/client/public/auth/login";

    private static final String USERS_ENDPOINT =
            "/api/admin/users";

    public Response register(Map<String, Object> requestBody) {

        return given()
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(requestBody)
                .when()
                .post(REGISTER_ENDPOINT);
    }

    public Response login(String username, String password) {

        return given()
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(Map.of(
                        "username", username,
                        "password", password
                ))
                .when()
                .post(LOGIN_ENDPOINT);
    }

    public boolean usernameExists(String username) {

        String adminToken =
                new PlantApiClient().tokenFor("Admin");

        int page = 1;

        while (true) {

            Response response = given()
                    .baseUri(BASE_URL)
                    .accept(ContentType.JSON)
                    .auth().oauth2(adminToken)
                    .queryParam("page", page)
                    .queryParam("size", 10)
                    .queryParam("search", username)
                    .when()
                    .get(USERS_ENDPOINT);

            response.then().statusCode(200);

            if (!response.jsonPath().getBoolean("success")) {
                throw new AssertionError(
                        "Admin user search was unsuccessful");
            }

            List<Map<String, Object>> users =
                    response.jsonPath().getList("data.content");

            for (Map<String, Object> user : users) {

                String existingUsername =
                        String.valueOf(user.get("username"));

                if (username.equalsIgnoreCase(existingUsername)) {
                    return true;
                }
            }

            if (response.jsonPath().getBoolean("data.last")
                    || response.jsonPath().getInt("data.totalPages") <= page) {
                return false;
            }

            page++;
        }
    }
}