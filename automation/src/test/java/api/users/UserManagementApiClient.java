package api.users;

import api.plants.PlantApiClient;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static utils.plants.PlantStoreConfig.BASE_URL;

public class UserManagementApiClient {

    private static final String USERS_ENDPOINT =
            "/api/admin/users";

    private final PlantApiClient authClient =
            new PlantApiClient();

    // Authentication

    public String tokenFor(String role) {
        return authClient.tokenFor(role);
    }

    // Request configuration

    private RequestSpecification request(String token) {

        RequestSpecification request = given()
                .baseUri(BASE_URL)
                .accept(ContentType.JSON);

        if (token != null) {
            request.auth().oauth2(token);
        }

        return request;
    }

    // GET - Retrieve client user list

    public Response listUsers(
            Map<String, ?> queryParams,
            String token) {

        return request(token)
                .queryParams(queryParams)
                .get(USERS_ENDPOINT);
    }

    // PATCH - Deactivate client account

    public Response deactivateUser(int userId, String token) {

        return request(token)
                .patch(USERS_ENDPOINT + "/" + userId + "/deactivate");
    }


    // PATCH - Activate client account

    public Response activateUser(int userId, String token) {

        return request(token)
                .patch(USERS_ENDPOINT + "/" + userId + "/activate");
    }

    public Response registerClient(String username, String fullName,
                                   String email, String password) {

        Map<String, String> requestBody = Map.of(
                "username", username,
                "fullName", fullName,
                "email", email,
                "password", password,
                "confirmPassword", password
        );

        return given()
                .baseUri(BASE_URL)
                .contentType("application/json")
                .accept("application/json")
                .body(requestBody)
                .when()
                .post("/api/client/public/auth/register");
    }
}