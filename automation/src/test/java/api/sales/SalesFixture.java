package api.sales;

import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;
import static utils.plants.PlantStoreConfig.BASE_URL;

/** Scenario-owned data. Never sells or deletes someone else's plant or sale. */
public final class SalesFixture {
    public record Plant(int id, String name, int stock, BigDecimal price) {}

    private final SalesApiClient api;
    private final List<Plant> plants = new ArrayList<>();
    private final String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    private String admin;
    private Integer mainId;
    private Integer subId;

    public SalesFixture(SalesApiClient api) {
        this.api = api;
    }

    public String admin() {
        if (admin == null) admin = api.tokenFor("Admin");
        return admin;
    }

    private void prepare() {
        assertTrue("Use an isolated LOCAL QA database and -Dqa.sales.allowWrites=true for @writes scenarios",
                Boolean.getBoolean("qa.sales.allowWrites"));
        String host = java.net.URI.create(BASE_URL).getHost();
        assertTrue("Sales write tests are restricted to a local training app",
                "localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host) || "::1".equals(host) || "[::1]".equals(host));
        if (mainId == null) {
            mainId = create("categories", Map.of("name", "M" + suffix));
            subId = create("categories", Map.of("name", "S" + suffix, "parentId", mainId));
        }
    }

    private int create(String resource, Map<String, Object> body) {
        Response response = api.createFixture(admin(), resource, body);
        response.then().statusCode(201);
        return response.jsonPath().getInt("data.id");
    }

    public Plant plant(String label, int stock) {
        prepare();
        String name = label + " " + suffix;
        BigDecimal price = new BigDecimal("25.00");
        int id = create("plants", Map.of("name", name, "categoryId", subId,
                "quantity", stock, "price", price));
        Plant plant = new Plant(id, name, stock, price);
        plants.add(plant);
        return plant;
    }

    public int stock(Plant plant) {
        return api.getPlant(admin(), plant.id()).then().statusCode(200)
                .extract().jsonPath().getInt("data.quantity");
    }

    public int adminSale(Plant plant, int quantity) {
        return api.createSale(admin(), Map.of("plantId", plant.id(), "quantity", quantity))
                .then().statusCode(201).extract().jsonPath().getInt("data.id");
    }

    public void clientSale(Plant plant, int quantity) {
        api.clientPurchase(api.tokenFor("Client"), plant.id(), quantity).then().statusCode(201);
    }

    public List<Map<String, Object>> allSales(Map<String, ?> filters) {
        List<Map<String, Object>> rows = new ArrayList<>();
        Map<String, Object> query = new LinkedHashMap<>();
        query.putAll(filters);
        query.put("size", 100);
        query.putIfAbsent("sortBy", "soldDate");
        query.putIfAbsent("sortDir", "desc");
        for (int page = 1; ; page++) {
            query.put("page", page);
            Response result = api.listSales(admin(), query);
            result.then().statusCode(200);
            List<Map<String, Object>> content = result.jsonPath().getList("data.content");
            assertNotNull("Sales response must contain data.content", content);
            rows.addAll(content);
            if (page >= result.jsonPath().getInt("data.totalPages")) return rows;
        }
    }

    public List<Map<String, Object>> salesFor(Plant plant) {
        return allSales(Map.of("search", plant.name())).stream()
                .filter(sale -> samePlant(sale, plant)).toList();
    }

    private boolean samePlant(Map<String, Object> sale, Plant plant) {
        Object plantId = sale.get("plantId");
        assertTrue("Sales rows must identify their plant by plantId or plantName", plantId != null || sale.containsKey("plantName"));
        if (plantId != null) return Integer.toString(plant.id()).equals(plantId.toString());
        return plant.name().equals(sale.get("plantName"));
    }

    /** Query only uniquely named fixtures; delete matching sales before deleting plants/categories. */
    public void cleanup() {
        List<Throwable> failures = new ArrayList<>();
        for (Plant plant : plants.reversed()) {
            try {
                for (Map<String, Object> sale : salesFor(plant)) {
                    int id = Integer.parseInt(sale.get("id").toString());
                    api.deleteSale(admin(), id).then().statusCode(200);
                }
                api.deleteFixture(admin(), "plants", plant.id()).then().statusCode(200);
            } catch (RuntimeException | AssertionError e) {
                failures.add(e);
            }
        }
        try {
            if (subId != null) api.deleteFixture(admin(), "categories", subId).then().statusCode(200);
        } catch (RuntimeException | AssertionError e) { failures.add(e); }
        try {
            if (mainId != null) api.deleteFixture(admin(), "categories", mainId).then().statusCode(200);
        } catch (RuntimeException | AssertionError e) { failures.add(e); }
        if (!failures.isEmpty()) {
            AssertionError error = new AssertionError("Sales fixture cleanup failed; inspect only unique test records " + suffix);
            failures.forEach(error::addSuppressed);
            throw error;
        }
    }
}
