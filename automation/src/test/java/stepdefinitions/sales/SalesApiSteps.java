package stepdefinitions.sales;

import api.sales.SalesApiClient;
import api.sales.SalesFixture;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.Scenario;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public final class SalesApiSteps {
    private final SalesApiClient api = new SalesApiClient();
    private final SalesFixture fixture = new SalesFixture(api);
    private SalesFixture.Plant plant;
    private String token;
    private Response response;
    private Integer saleId;

    @Given("a {string} role for sales API requests")
    public void role(String role) {
        token = role.equals("Admin") ? fixture.admin() : api.tokenFor(role);
    }

    @Given("a sales API test plant {string} with stock {int}")
    public void testPlant(String name, int stock) {
        plant = fixture.plant(name, stock);
    }

    @Given("the sales API test plant has an admin sale of {int} units")
    public void existingAdminSale(int quantity) {
        saleId = fixture.adminSale(plant, quantity);
    }

    @Given("the sales API test plant has a client purchase of {int} units")
    public void existingClientSale(int quantity) {
        fixture.clientSale(plant, quantity);
    }

    @When("I submit a sales API request with plant {string} and quantity {string}")
    public void submit(String plantValue, String quantity) {
        Map<String, Object> body = new LinkedHashMap<>();
        if (plantValue.equals("fixture")) body.put("plantId", plant.id());
        else if (plantValue.equals("missing-id")) {
            int missing = 99999;
            api.getPlant(fixture.admin(), missing).then().statusCode(404);
            body.put("plantId", missing);
        } else assertEquals("omitted", plantValue);
        if (!quantity.equals("omitted")) body.put("quantity", new BigDecimal(quantity));
        response = api.createSale(token, body);
    }

    @When("I request the admin sales list with size {int}")
    public void size(int size) {
        response = api.listSales(token, Map.of("size", size));
    }

    @When("I request the admin sales list searching for {string}")
    public void search(String query) {
        response = api.listSales(token, Map.of("search", query, "sortBy", "soldDate", "sortDir", "desc"));
    }

    @When("I request the admin sales list from {string} to {string}")
    public void dates(String from, String to) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("customerType", "ALL");
        query.put("page", 1);
        query.put("size", 10);
        query.put("sortBy", "soldDate");
        query.put("sortDir", "desc");
        if (!from.equals("omitted")) query.put("soldFrom", from);
        if (!to.equals("omitted")) query.put("soldTo", to);
        response = api.listSales(token, query);
    }

    @When("I delete the prepared sale through the sales API")
    public void delete() {
        assertNotNull(saleId);
        response = api.deleteSale(token, saleId);
    }

    @Then("the sales API status should be {int}")
    public void status(int status) {
        response.then().statusCode(status);
        assertEquals("Response success flag", status < 400, response.jsonPath().getBoolean("success"));
    }

    @Then("the sales API message should be {string}")
    public void message(String expected) {
        assertEquals(expected, response.jsonPath().getString("message"));
    }

    @Then("the sales API field {string} should report {string}")
    public void field(String field, String expected) {
        assertEquals(expected, response.jsonPath().getString("errors." + field));
    }

    @Then("the created admin sale should contain quantity {int} at unit price {bigdecimal} and total {bigdecimal}")
    public void saleDetails(int quantity, BigDecimal unitPrice, BigDecimal total) {
        assertEquals(quantity, response.jsonPath().getInt("data.quantity"));
        assertEquals(0, unitPrice.compareTo(new BigDecimal(response.jsonPath().getString("data.unitPrice"))));
        assertEquals(0, total.compareTo(new BigDecimal(response.jsonPath().getString("data.totalPrice"))));
        assertEquals("Admin", response.jsonPath().getString("data.customer"));
        assertEquals("ADMIN", response.jsonPath().getString("data.customerType"));
        assertNotNull(response.jsonPath().get("data.id"));
    }

    @Then("the sales API test plant stock should be {int}")
    public void stock(int quantity) {
        assertEquals(quantity, fixture.stock(plant));
    }

    @Then("the sales API test plant should not have any sale")
    public void noSale() {
        assertTrue("Unexpected sale exists for the fixture", fixture.salesFor(plant).isEmpty());
    }

    @Then("the sales API test plant should not appear in the in-stock list")
    public void notInStock() {
        Response result = api.inStock(fixture.admin());
        result.then().statusCode(200);
        List<Integer> ids = result.jsonPath().getList("data.id", Integer.class);
        assertNotNull("Expected in-stock data array", ids);
        assertFalse(ids.contains(plant.id()));
    }

    @Then("the sales API should return a valid paginated list")
    public void paginatedList() {
        assertNotNull("Missing list content", response.jsonPath().getList("data.content"));
        assertTrue(response.jsonPath().getInt("data.totalElements") >= 0);
    }

    @Then("all matching sales API records should be admin sales sorted newest first")
    public void adminRecords() {
        paginatedList();
        List<Map<String, Object>> rows = fixture.allSales(Map.of("search", "ADMIN"));
        assertFalse("Expected at least one seeded Admin sale", rows.isEmpty());
        assertTrue("Expected the prepared sale in search results",
                rows.stream().anyMatch(row -> saleId.toString().equals(String.valueOf(row.get("id")))));
        Instant previous = null;
        for (Map<String, Object> row : rows) {
            assertEquals("Admin", row.get("customer"));
            assertEquals("ADMIN", row.get("customerType"));
            Instant date = Instant.parse(String.valueOf(row.get("soldDate")));
            if (previous != null) assertFalse("Incorrect descending sold date", date.isAfter(previous));
            previous = date;
        }
    }

    @Then("the deleted sales API response should not contain data")
    public void noData() {
        assertFalse("Delete response contains a data field", response.jsonPath().getMap("").containsKey("data"));
    }

    @After(value = "@225048N and @api", order = 10)
    public void cleanup(Scenario scenario) {
        try {
            if (response != null) scenario.log("HTTP " + response.statusCode() + "\n" + response.asPrettyString());
        } finally {
            fixture.cleanup();
        }
    }
}
