package api.clients;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static utils.plants.PlantStoreConfig.BASE_URL;

public class ClientAuthApiClient {

    private static final String REGISTER_ENDPOINT =
            "/api/client/public/auth/register";

    private static final String LOGIN_ENDPOINT =
            "/api/client/public/auth/login";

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
}