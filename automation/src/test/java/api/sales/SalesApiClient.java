package api.sales;

import api.plants.PlantApiClient;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static utils.plants.PlantStoreConfig.BASE_URL;

/** REST Assured operations for the Admin Sales and sales test data APIs. */
public final class SalesApiClient {
    private static final String SALES = "/api/admin/sales";
    private final PlantApiClient auth = new PlantApiClient();

    public String tokenFor(String role) {
        return auth.tokenFor(role);
    }

    private RequestSpecification request(String token) {
        RequestSpecification request = given().baseUri(BASE_URL).accept(ContentType.JSON);
        if (token != null) request.auth().oauth2(token);
        return request;
    }

    public Response createSale(String token, Map<String, Object> body) {
        return request(token).contentType(ContentType.JSON).body(body).post(SALES);
    }

    public Response listSales(String token, Map<String, ?> query) {
        return request(token).queryParams(query).get(SALES);
    }

    public Response deleteSale(String token, int id) {
        return request(token).delete(SALES + "/{id}", id);
    }

    public Response inStock(String token) {
        return request(token).get("/api/admin/plants/in-stock");
    }

    public Response getPlant(String token, int id) {
        return request(token).get("/api/admin/plants/{id}", id);
    }

    public Response createFixture(String token, String resource, Map<String, Object> body) {
        if (!resource.equals("plants") && !resource.equals("categories"))
            throw new IllegalArgumentException("Unsupported fixture: " + resource);
        return request(token).contentType(ContentType.JSON).body(body).post("/api/admin/" + resource);
    }

    public Response deleteFixture(String token, String resource, int id) {
        if (!resource.equals("plants") && !resource.equals("categories"))
            throw new IllegalArgumentException("Unsupported fixture: " + resource);
        return request(token).delete("/api/admin/" + resource + "/{id}", id);
    }

    public Response clientPurchase(String token, int plantId, int quantity) {
        return request(token).contentType(ContentType.JSON)
                .body(Map.of("plantId", plantId, "quantity", quantity))
                .post("/api/client/purchases");
    }
}
