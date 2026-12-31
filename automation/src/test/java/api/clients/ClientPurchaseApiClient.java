package api.clients;

import api.plants.PlantApiClient;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static utils.plants.PlantStoreConfig.BASE_URL;

public class ClientPurchaseApiClient {

    private static final String PURCHASES_ENDPOINT =
            "/api/client/purchases";

    private static final String BUY_INFO_ENDPOINT =
            "/api/client/plants/{id}/buy-info";

    private final PlantApiClient plantApiClient =
            new PlantApiClient();

    public String tokenFor(String role) {

        return plantApiClient.tokenFor(role);
    }

    private RequestSpecification request(String token) {

        RequestSpecification request = given()
                .baseUri(BASE_URL)
                .accept(ContentType.JSON);

        if (token != null && !token.isBlank()) {
            request.auth().oauth2(token);
        }

        return request;
    }

    public Response purchase(
            int plantId,
            int quantity,
            String token) {

        return request(token)
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "plantId", plantId,
                        "quantity", quantity
                ))
                .when()
                .post(PURCHASES_ENDPOINT);
    }

    public Response getPurchases(String token) {

        return request(token)
                .when()
                .get(PURCHASES_ENDPOINT);
    }

    public Response getPurchases(
            int page,
            int size,
            String token) {

        return request(token)
                .queryParam("page", page)
                .queryParam("size", size)
                .when()
                .get(PURCHASES_ENDPOINT);
    }

    public Response getBuyInfo(
            int plantId,
            String token) {

        return request(token)
                .pathParam("id", plantId)
                .when()
                .get(BUY_INFO_ENDPOINT);
    }
}