package api.plants.management;

import api.plants.PlantApiClient;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static utils.plants.PlantStoreConfig.BASE_URL;

public class AdminPlantApiClient {

    private static final String PLANTS_ENDPOINT =
            "/api/admin/plants";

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

    // POST - Create a plant

    public Response createPlant(
            Map<String, Object> body,
            String token) {

        return request(token)
                .contentType(ContentType.JSON)
                .body(body)
                .post(PLANTS_ENDPOINT);
    }

    // GET - Retrieve plant list

    public Response listPlants(
            Map<String, ?> queryParams,
            String token) {

        return request(token)
                .queryParams(queryParams)
                .get(PLANTS_ENDPOINT);
    }

    // GET - Retrieve a plant by ID

    public Response getPlantById(
            int id,
            String token) {

        return request(token)
                .get(PLANTS_ENDPOINT + "/{id}", id);
    }

    // PUT - Update a plant

    public Response updatePlant(
            int id,
            Map<String, Object> body,
            String token) {

        return request(token)
                .contentType(ContentType.JSON)
                .body(body)
                .put(PLANTS_ENDPOINT + "/{id}", id);
    }

    // DELETE - Delete a plant

    public Response deletePlant(
            int id,
            String token) {

        return request(token)
                .delete(PLANTS_ENDPOINT + "/{id}", id);
    }
}