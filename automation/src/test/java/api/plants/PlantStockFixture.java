package api.plants;

import io.restassured.http.ContentType;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/** Owns only the records created for one stock scenario. */
public class PlantStockFixture {
    private final PlantApiClient api = new PlantApiClient();
    private final String adminToken = api.tokenFor("Admin");
    private Integer mainId;
    private Integer subId;
    private Integer plantId;
    private String name;

    public void create(String plant, int quantity) {
        // Category names allow at most ten characters. Use letters for both names and plant suffixes.
        String suffix = ThreadLocalRandom.current().ints(8, 'A', 'Z' + 1)
                .mapToObj(c -> Character.toString(c)).collect(Collectors.joining());
        mainId = createRecord("categories", Map.of("name", "M" + suffix));
        subId = createRecord("categories", Map.of("name", "S" + suffix, "parentId", mainId));
        name = plant + " " + suffix;
        plantId = createRecord("plants", Map.of("name", name, "categoryId", subId,
                "quantity", quantity, "price", 3500));
    }

    private int createRecord(String resource, Map<String, Object> body) {
        return api.request(adminToken).contentType(ContentType.JSON).body(body)
                .post("/api/admin/" + resource)
                .then().statusCode(201).extract().jsonPath().getInt("data.id");
    }

    public String name() {
        return name;
    }

    public int id() {
        return plantId;
    }

    public int quantity() {
        return api.request(adminToken).get("/api/admin/plants/{id}", plantId)
                .then().statusCode(200).extract().jsonPath().getInt("data.quantity");
    }

    public void removeUnsoldRecords() {
        if (plantId != null) delete("plants", plantId);
        if (subId != null) delete("categories", subId);
        if (mainId != null) delete("categories", mainId);
    }

    private void delete(String resource, int id) {
        api.request(adminToken).delete("/api/admin/" + resource + "/{id}", id)
                .then().statusCode(200);
    }
}
