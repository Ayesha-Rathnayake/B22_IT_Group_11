package api.dashboard;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static utils.plants.PlantStoreConfig.BASE_URL;

public class AdminDashboardApiClient {

    private static final String DASHBOARD_ENDPOINT =
            "/api/admin/dashboard/summary";

    public Response getDashboardSummary(String token) {

        return given()
                .baseUri(BASE_URL)
                .accept(ContentType.JSON)
                .auth().oauth2(token)
                .get(DASHBOARD_ENDPOINT);
    }
}