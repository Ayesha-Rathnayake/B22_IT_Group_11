package stepdefinitions;

import api.CategoryApiClient;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.restassured.response.Response;
import org.junit.Assert;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CategoryApiSteps {
    private CategoryApiClient apiClient;
    private Response response;
    private Long fixtureIndoorId;
    private Long fixtureSubcategoryId;
    private Long fixtureCategoryId;
    private Long filterParentId;
    private final List<Long> fixtureCreatedIds = new ArrayList<>();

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
        List<Integer> ids = existing.jsonPath().getList("data.content.id", Integer.class);
        for (int index = 0; index < names.size(); index++) {
            Integer parentId = index < parentIds.size() ? parentIds.get(index) : null;
            if (name.equalsIgnoreCase(names.get(index)) && parentId == null) {
                fixtureIndoorId = ids.get(index).longValue();
                return;
            }
        }

        response = apiClient.createCategory(name, null);
        Assert.assertEquals(201, response.statusCode());
        Assert.assertTrue(response.jsonPath().getBoolean("success"));
        fixtureIndoorId = response.jsonPath().getLong("data.id");
        fixtureCreatedIds.add(fixtureIndoorId);
    }

    @Given("a subcategory named {string} exists under main category {string}")
    public void subcategoryExists(String name, String parentName) {
        if (fixtureIndoorId == null) {
            mainCategoryExists(parentName);
        }
        Response existing = apiClient.getCategoryList(Map.of("search", name, "size", 100));
        Assert.assertEquals(200, existing.statusCode());
        List<String> names = existing.jsonPath().getList("data.content.name", String.class);
        List<Integer> parentIds = existing.jsonPath().getList("data.content.parentId", Integer.class);
        for (int index = 0; index < names.size(); index++) {
            Integer parentId = index < parentIds.size() ? parentIds.get(index) : null;
            if (name.equalsIgnoreCase(names.get(index))
                    && fixtureIndoorId.equals(parentId == null ? null : parentId.longValue())) {
                fixtureSubcategoryId = existing.jsonPath()
                        .getList("data.content.id", Integer.class).get(index).longValue();
                return;
            }
        }
        Response created = apiClient.createCategory(name, fixtureIndoorId);
        Assert.assertEquals(201, created.statusCode());
        Assert.assertTrue(created.jsonPath().getBoolean("success"));
        fixtureSubcategoryId = created.jsonPath().getLong("data.id");
        fixtureCreatedIds.add(fixtureSubcategoryId);
    }

    @When("the admin filters categories by parent {string}")
    public void filterCategoriesByParent(String parentName) {
        Assert.assertNotNull(fixtureIndoorId);
        filterParentId = fixtureIndoorId;
        response = apiClient.getCategoryList(Map.of("parentId", filterParentId, "size", 100));
    }

    @Then("all category results should belong to parent {string}")
    public void allResultsShouldBelongToParent(String parentName) {
        Assert.assertEquals(200, requireResponse().statusCode());
        List<Integer> parentIds = requireResponse().jsonPath()
                .getList("data.content.parentId", Integer.class);
        Assert.assertFalse("The filtered category list should not be empty.", parentIds.isEmpty());
        for (Integer parentId : parentIds) {
            Assert.assertEquals(filterParentId, parentId == null ? null : parentId.longValue());
        }
    }

    @When("the admin creates main category {string}")
    public void createMainCategory(String name) {
        response = apiClient.createCategory(name, null);
        if (response.statusCode() == 201 && response.jsonPath().getBoolean("success")) {
            fixtureCreatedIds.add(response.jsonPath().getLong("data.id"));
        }
    }

    @When("the admin creates subcategory {string} under main category {string}")
    public void createSubcategory(String name, String parentName) {
        mainCategoryExists(parentName);
        response = apiClient.createCategory(name, fixtureIndoorId);
        if (response.statusCode() == 201 && response.jsonPath().getBoolean("success")) {
            fixtureCreatedIds.add(response.jsonPath().getLong("data.id"));
        }
    }

    @When("the admin creates category {string} under subcategory {string}")
    public void createUnderSubcategory(String name, String subcategoryName) {
        Assert.assertNotNull(fixtureSubcategoryId);
        response = apiClient.createCategory(name, fixtureSubcategoryId);
    }

    @Then("the parent validation response should report {string}")
    public void parentValidation(String message) {
        Assert.assertEquals(400, requireResponse().statusCode());
        Assert.assertFalse(requireResponse().jsonPath().getBoolean("success"));
        Assert.assertEquals("Validation failed",
                requireResponse().jsonPath().getString("message"));
        Assert.assertEquals(message,
                requireResponse().jsonPath().getString("errors.parentId"));
    }

    @When("the admin submits a category without a name")
    public void submitCategoryWithoutName() {
        response = apiClient.createCategoryBody(Map.of("parentId", 0));
    }

    @Then("the validation response should report {string} for category name")
    public void categoryNameValidation(String message) {
        Assert.assertFalse(requireResponse().jsonPath().getBoolean("success"));
        Assert.assertEquals("Validation failed",
                requireResponse().jsonPath().getString("message"));
        Assert.assertEquals(message,
                requireResponse().jsonPath().getString("errors.name"));
    }

    @When("the admin creates category {string}")
    public void createCategoryDirectly(String name) {
        response = apiClient.createCategory(name, null);
        if (response.statusCode() == 201 && response.jsonPath().getBoolean("success")) {
            fixtureCategoryId = response.jsonPath().getLong("data.id");
            fixtureCreatedIds.add(fixtureCategoryId);
        }
    }

    @When("the admin assigns category {string} as its own parent")
    public void assignOwnParent(String name) {
        if (fixtureCategoryId == null) {
            createCategoryDirectly(name);
        }
        Assert.assertNotNull(fixtureCategoryId);
        response = apiClient.updateCategory(fixtureCategoryId,
                name, fixtureCategoryId);
    }

    @Then("there should be exactly one main category named {string}")
    public void exactlyOneMainCategory(String name) {
        Response list = apiClient.getCategoryList(Map.of("search", name, "size", 100));
        Assert.assertEquals(200, list.statusCode());
        List<String> names = list.jsonPath().getList("data.content.name", String.class);
        List<Integer> parentIds = list.jsonPath().getList("data.content.parentId", Integer.class);
        int count = 0;
        for (int index = 0; index < names.size(); index++) {
            Integer parentId = index < parentIds.size() ? parentIds.get(index) : null;
            if (name.equalsIgnoreCase(names.get(index)) && parentId == null) {
                count++;
            }
        }
        Assert.assertEquals(1, count);
    }

    @When("the client creates category {string}")
    public void clientCreatesCategory(String name) {
        response = apiClient.createCategoryAsClient(name, null);
    }

    @Then("the authorization response should be forbidden with success false")
    public void forbiddenAuthorizationResponse() {
        Assert.assertEquals(403, requireResponse().statusCode());
        Assert.assertFalse(requireResponse().jsonPath().getBoolean("success"));
        Assert.assertEquals("You do not have permission to access this resource",
                requireResponse().jsonPath().getString("message"));
    }

    @Then("no category named {string} should have been created")
    public void noCategoryCreated(String name) {
        Response list = apiClient.getCategoryList(Map.of("search", name, "size", 100));
        Assert.assertEquals(200, list.statusCode());
        List<String> names = list.jsonPath().getList("data.content.name", String.class);
        Assert.assertFalse("The unauthorized request created a category.",
                names.stream().anyMatch(value -> name.equalsIgnoreCase(value)));
    }

    @When("the admin deletes main category {string} with two subcategories")
    public void deleteMainWithTwoSubcategories(String name) {
        mainCategoryExists(name);
        subcategoryExists("Roses", name);
        subcategoryExists("Tools", name);
        response = apiClient.deleteCategory(fixtureIndoorId);
    }

    @Then("the deletion conflict should report {string}")
    public void deletionConflict(String message) {
        Assert.assertEquals(409, requireResponse().statusCode());
        Assert.assertFalse(requireResponse().jsonPath().getBoolean("success"));
        Assert.assertEquals(message, requireResponse().jsonPath().getString("message"));
    }

    @Then("the duplicate response should be a conflict")
    public void duplicateConflict() {
        Assert.assertFalse(requireResponse().jsonPath().getBoolean("success"));
        Assert.assertEquals(409, requireResponse().statusCode());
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

    @After("@category-fixture")
    public void cleanCategoryFixture(Scenario scenario) {
        for (int index = fixtureCreatedIds.size() - 1; index >= 0; index--) {
            Long id = fixtureCreatedIds.get(index);
            Response cleanup = apiClient.deleteCategory(id);
            scenario.log("Cleaned temporary category ID " + id + " with HTTP " + cleanup.statusCode());
        }
        fixtureIndoorId = null;
        fixtureSubcategoryId = null;
        fixtureCategoryId = null;
        filterParentId = null;
        fixtureCreatedIds.clear();
    }
}
