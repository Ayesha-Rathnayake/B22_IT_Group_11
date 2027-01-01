package stepdefinitions.plants;

import api.plants.PlantApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class PlantApiSteps {
    private PlantApiClient api;
    private Response response;
    private JsonNode data;

    @Given("the public plant API client is configured")
    public void configurePlantApi() {
        api = new PlantApiClient();
    }

    @When("a guest requests the public plant catalog")
    public void defaultCatalog() {
        response = api.catalog(Map.of(), null);
    }

    @When("a guest requests the public plant catalog with")
    public void catalogQuery(DataTable query) {
        response = api.catalog(query.asMap(), null);
    }

    @When("the public plant catalog is requested with token {string}")
    public void catalogWithToken(String token) {
        response = api.catalog(Map.of(), token);
    }

    @When("a guest requests the public plant categories")
    public void categories() {
        response = api.categories();
    }

    @When("the {string} requests public details for plant {int}")
    public void details(String role, int id) {
        response = api.details(id, api.tokenFor(role));
    }

    @When("a guest posts the following JSON to the public plant catalog")
    public void postCatalog(String json) {
        response = api.postCatalog(json);
    }

    @Then("the plant API succeeds with {string}")
    public void success(String message) {
        assertEquals(200, response.statusCode());
        JsonNode body = response.as(JsonNode.class);
        assertTrue(body.required("success").booleanValue());
        assertEquals(message, body.required("message").textValue());
        data = body.required("data").requireNonNull();
    }

    @Then("the plant API returns only error {int} with {string}")
    public void error(int status, String message) {
        assertEquals(status, response.statusCode());
        assertEquals(JsonNodeFactory.instance.objectNode().put("success", false).put("message", message),
                response.as(JsonNode.class));
    }

    private JsonNode content() {
        JsonNode items = data.required("content");
        assertTrue("data.content must be an array", items.isArray());
        return items;
    }

    @Then("catalog page {int} has size {int}, {int} total plants and {int} pages")
    public void pagination(int page, int size, int total, int pages) {
        assertEquals(page, data.required("page").intValue());
        assertEquals(size, data.required("size").intValue());
        assertEquals(total, data.required("totalElements").intValue());
        assertEquals(pages, data.required("totalPages").intValue());
    }

    @Then("the API lists {int} plants alphabetically from {string} to {string}")
    public void alphabetical(int count, String first, String last) {
        List<String> names = new ArrayList<>();
        content().forEach(plant -> names.add(plant.required("name").textValue()));
        assertEquals(count, names.size());
        assertEquals(first, names.getFirst());
        assertEquals(last, names.getLast());
        assertEquals(names.stream().sorted().toList(), names);
    }

    @Then("these are the ordered categories and subcategories")
    public void categoryTree(DataTable table) {
        List<List<String>> actual = new ArrayList<>();
        assertTrue(data.isArray());
        for (JsonNode category : data) {
            List<String> children = new ArrayList<>();
            category.required("subCategories").forEach(child -> children.add(child.required("name").textValue()));
            actual.add(List.of(category.required("name").textValue(), String.join(", ", children)));
        }
        assertEquals(table.cells(), actual);
    }

    @Then("the API returns {int} matching plant(s)")
    public void resultCount(int expected) {
        assertEquals(expected, data.required("totalElements").numberValue());
        assertEquals(expected, content().size());
    }

    @Then("the only result is {string} with ID {int}")
    public void onlyResult(String name, int id) {
        assertPlant(content().get(0), name, id);
    }

    @Then("every API result belongs to {string} with the following category counts")
    public void parentCategory(String parent, DataTable counts) {
        Map<Integer, Integer> actual = new HashMap<>();
        for (JsonNode plant : content()) {
            assertEquals(parent, plant.required("parentCategoryName").textValue());
            actual.merge(plant.required("categoryId").intValue(), 1, Integer::sum);
        }
        assertEquals(counts.asMap(Integer.class, Integer.class), actual);
    }

    @Then("every API result is in category {int} named {string}")
    public void subcategory(int id, String name) {
        for (JsonNode plant : content()) {
            assertEquals(id, plant.required("categoryId").intValue());
            assertEquals(name, plant.required("categoryName").textValue());
        }
    }

    @Then("prices descend from {string} at {double} to {string} at {double}")
    public void priceOrder(String first, double highest, String last, double lowest) {
        JsonNode plants = content();
        assertEquals(first, plants.get(0).required("name").textValue());
        assertEquals(highest, plants.get(0).required("price").doubleValue(), 0);
        assertEquals(last, plants.get(plants.size() - 1).required("name").textValue());
        assertEquals(lowest, plants.get(plants.size() - 1).required("price").doubleValue(), 0);
        for (int i = 1; i < plants.size(); i++) {
            assertTrue("Price increased at index " + i, plants.get(i - 1).required("price").doubleValue()
                    >= plants.get(i).required("price").doubleValue());
        }
    }

    @Then("{string} ID {int} immediately precedes {string} ID {int} at {double}")
    public void priceTie(String first, int firstId, String second, int secondId, double price) {
        JsonNode plants = content();
        for (int i = 0; i < plants.size() - 1; i++) {
            if (plants.get(i).required("id").intValue() == firstId) {
                assertPlant(plants.get(i), first, firstId);
                assertPlant(plants.get(i + 1), second, secondId);
                assertEquals(price, plants.get(i).required("price").doubleValue(), 0);
                assertEquals(price, plants.get(i + 1).required("price").doubleValue(), 0);
                return;
            }
        }
        fail(first + " is missing or has no following plant");
    }

    @Then("the API page is empty and marked last")
    public void emptyPage() {
        assertEquals(0, content().size());
        assertTrue(data.required("last").booleanValue());
    }

    private void assertPlant(JsonNode plant, String name, int id) {
        assertEquals(name, plant.required("name").textValue());
        assertEquals(id, plant.required("id").intValue());
    }

    @Then("the API details identify {string} with ID {int}")
    public void plantIdentity(String name, int id) {
        assertPlant(data, name, id);
    }

    @Then("stock is {string} labelled {string} with quantity {word} and canBuy {word}")
    public void stock(String status, String label, String quantity, String canBuy) {
        assertEquals(status, data.required("stockStatus").textValue());
        assertEquals(label, data.required("stockLabel").textValue());
        // Distinguish a JSON null from an omitted field or the string "null".
        assertEquals(quantity, data.required("availableQuantity").toString());
        assertEquals(canBuy, data.required("canBuy").toString());
    }
}
