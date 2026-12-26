package stepdefinitions;

import api.CategoryApiClient;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.restassured.response.Response;
import org.junit.Assert;

import java.util.List;
import java.util.Map;

public class CategoryApiSteps {
    private CategoryApiClient apiClient;
    private Response response;
    private Long fixtureIndoorId;

    @Given("the Category Management API is available")
    public void theCategoryManagementApiIsAvailable() {
        apiClient = new CategoryApiClient();
    }

    @When("the admin requests the category list")
    public void theAdminRequestsTheCategoryList() {
        response = apiClient.getCategoryList();
    }

    @Given("a main category named {string} exists")
    public void mainCategoryExists(String name) {
        Response existing = apiClient.getCategoryList(Map.of("search", name, "size", 100));
        Assert.assertEquals(200, existing.statusCode());
        List<String> names = existing.jsonPath().getList("data.content.name", String.class);
        List<Integer> parentIds = existing.jsonPath().getList("data.content.parentId", Integer.class);
        for (int index = 0; index < names.size(); index++) {
            Integer parentId = index < parentIds.size() ? parentIds.get(index) : null;
            if (name.equalsIgnoreCase(names.get(index)) && parentId == null) {
                return;
            }
        }

        response = apiClient.createCategory(name, null);
        Assert.assertEquals(201, response.statusCode());
        Assert.assertTrue(response.jsonPath().getBoolean("success"));
        fixtureIndoorId = response.jsonPath().getLong("data.id");
    }

    @When("the admin searches categories with {string}")
    public void theAdminSearchesCategories(String search) {
        response = apiClient.getCategoryList(Map.of("search", search, "size", 100));
    }

    @Then("the category list should contain {string} and not {string}")
    public void theCategoryListShouldContainAndNot(String included, String excluded) {
        List<String> names = requireResponse().jsonPath()
                .getList("data.content.name", String.class);
        Assert.assertNotNull(names);
        Assert.assertTrue("Expected " + included + " in search results.", names.stream()
                .anyMatch(name -> name.equalsIgnoreCase(included)));
        Assert.assertFalse("Did not expect " + excluded + " in search results.", names.stream()
                .anyMatch(name -> name.equalsIgnoreCase(excluded)));
    }

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int expectedStatusCode) {
        Assert.assertEquals(expectedStatusCode, requireResponse().getStatusCode());
    }

    @Then("the category list response should be successful")
    public void theCategoryListResponseShouldBeSuccessful() {
        Assert.assertTrue(requireResponse().jsonPath().getBoolean("success"));
    }

    @Then("the category list should use the default pagination")
    public void theCategoryListShouldUseTheDefaultPagination() {
        Assert.assertEquals(1, requireResponse().jsonPath().getInt("data.page"));
        Assert.assertEquals(10, requireResponse().jsonPath().getInt("data.size"));
    }

    @Then("categories should be ordered by ID ascending")
    public void categoriesShouldBeOrderedByIdAscending() {
        List<Integer> categoryIds = requireResponse()
                .jsonPath()
                .getList("data.content.id", Integer.class);
        Assert.assertNotNull("The response should contain a category list.", categoryIds);

        for (int index = 1; index < categoryIds.size(); index++) {
            Integer previousId = categoryIds.get(index - 1);
            Integer currentId = categoryIds.get(index);
            Assert.assertNotNull("Category IDs should not be null.", previousId);
            Assert.assertNotNull("Category IDs should not be null.", currentId);
            Assert.assertTrue("Category IDs should be in ascending order.", previousId <= currentId);
        }
    }

    private Response requireResponse() {
        Assert.assertNotNull("The category list response is not available.", response);
        return response;
    }

    @After("@CAT-API-017 or @CAT-API-018")
    public void cleanCategoryFixture(Scenario scenario) {
        if (fixtureIndoorId != null) {
            Response cleanup = apiClient.deleteCategory(fixtureIndoorId);
            scenario.log("Cleaned temporary Indoor category ID " + fixtureIndoorId
                    + " with HTTP " + cleanup.statusCode());
        }
        fixtureIndoorId = null;
    }
}
