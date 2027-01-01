package stepdefinitions;

import api.CategoryApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.restassured.response.Response;
import org.junit.Assert;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CategoryApiSteps {
    private CategoryApiClient apiClient;
    private Response response;
    private Long fixtureIndoorId;
    private Long fixtureSubcategoryId;
    private Long fixtureCategoryId;
    private Long filterParentId;
    private final List<Long> fixtureCreatedIds = new ArrayList<>();
    private final List<Category020> category020Expected = new ArrayList<>();
    private final List<Long> category020CreatedIds = new ArrayList<>();
    private Scenario category020Scenario;

    @Before("@CAT-API-020")
    public void captureCategory020Scenario(Scenario scenario) {
        category020Scenario = scenario;
    }

    @Given("the Category Management API is available")
    public void theCategoryManagementApiIsAvailable() {
        apiClient = new CategoryApiClient();
    }

    @When("the admin requests the category list")
    public void theAdminRequestsTheCategoryList() {
        response = apiClient.getCategoryList();
    }

    @When("the admin requests categories sorted by parent name ascending for CAT-API-020")
    public void requestParentSortedCategories() {
        Response baseline = apiClient.getCategoryList(Map.of("size", 100));
        Assert.assertEquals(200, baseline.statusCode());

        Set<String> existingNames = new HashSet<>();
        List<String> names = baseline.jsonPath().getList("data.content.name", String.class);
        names.forEach(name -> existingNames.add(name.toLowerCase(Locale.ROOT)));

        String[] fixtureNames = {"Indoor", "Outdoor", "Cactus", "Ferns", "Flowers", "Shrub"};
        if (fixtureNamesAlreadyExist(existingNames, fixtureNames)) {
            fixtureNames = uniqueCategory020Names(existingNames);
        }

        Category020 indoor = createCategory020(fixtureNames[0], null, null);
        Category020 outdoor = createCategory020(fixtureNames[1], null, null);
        Category020 cactus = createCategory020(fixtureNames[2], indoor.id(), indoor.name());
        Category020 ferns = createCategory020(fixtureNames[3], indoor.id(), indoor.name());
        Category020 flowers = createCategory020(fixtureNames[4], outdoor.id(), outdoor.name());
        Category020 shrub = createCategory020(fixtureNames[5], outdoor.id(), outdoor.name());
        category020Expected.clear();
        category020Expected.addAll(List.of(indoor, outdoor, cactus, ferns, flowers, shrub));

        response = apiClient.getCategoryList(Map.of(
                "sortBy", "parent",
                "sortDir", "asc",
                "size", 100));
    }

    @Then("categories should be sorted by parent name ascending with ID tie-breaks")
    public void categoriesSortedByParentNameAndId() {
        Assert.assertEquals(200, requireResponse().statusCode());
        Assert.assertTrue(requireResponse().jsonPath().getBoolean("success"));

        JsonNode content = requireResponse().as(JsonNode.class)
                .required("data").required("content");
        Assert.assertTrue("Category content should be an array.", content.isArray());

        List<Category020> actual = new ArrayList<>();
        for (JsonNode category : content) {
            JsonNode parent = category.get("parentName");
            actual.add(new Category020(
                    category.required("id").longValue(),
                    category.required("name").textValue(),
                    parent == null || parent.isNull() ? null : parent.textValue()));
        }

        for (int index = 1; index < actual.size(); index++) {
            assertCategory020Order(actual.get(index - 1), actual.get(index));
        }
        category020Scenario.log("Actual category order: " + category020Order(actual));

        Set<Long> createdIds = Set.copyOf(category020CreatedIds);
        List<Category020> actualFixtures = actual.stream()
                .filter(category -> createdIds.contains(category.id()))
                .toList();
        category020Scenario.log("Expected fixture order: " + category020Order(category020Expected));
        Assert.assertEquals("The six scenario categories should appear in the expected order.",
                category020Expected, actualFixtures);
    }

    private String category020Order(List<Category020> categories) {
        return String.join(", ", categories.stream()
                .map(category -> category.parentName() == null
                        ? category.name() + " (main)"
                        : category.name() + " (" + category.parentName() + ")")
                .toList());
    }

    private boolean fixtureNamesAlreadyExist(Set<String> existingNames, String[] fixtureNames) {
        for (String name : fixtureNames) {
            if (existingNames.contains(name.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    private String[] uniqueCategory020Names(Set<String> existingNames) {
        for (int attempt = 0; attempt < 10; attempt++) {
            String suffix = UUID.randomUUID().toString().replace("-", "")
                    .substring(0, 6).toUpperCase(Locale.ROOT);
            String[] names = {
                    "IN" + suffix, "OU" + suffix, "CA" + suffix,
                    "FE" + suffix, "FL" + suffix, "SH" + suffix
            };
            if (!fixtureNamesAlreadyExist(existingNames, names)) {
                return names;
            }
        }
        throw new IllegalStateException("Could not generate unique CAT-API-020 category names.");
    }

    private Category020 createCategory020(String name, Long parentId, String parentName) {
        Response created = apiClient.createCategory(name, parentId);
        Assert.assertEquals("Could not create CAT-API-020 fixture category " + name,
                201, created.statusCode());
        Assert.assertTrue(created.jsonPath().getBoolean("success"));
        long id = created.jsonPath().getLong("data.id");
        category020CreatedIds.add(id);
        Category020 category = new Category020(id, name, parentName);
        category020Expected.add(category);
        return category;
    }

    private void assertCategory020Order(Category020 previous, Category020 current) {
        if (previous.parentName() == null) {
            if (current.parentName() == null) {
                Assert.assertTrue("Main categories should be ordered by ID ascending.",
                        previous.id() <= current.id());
            }
            return;
        }

        Assert.assertNotNull("Main categories must appear before subcategories.", current.parentName());
        int parentOrder = previous.parentName().compareToIgnoreCase(current.parentName());
        Assert.assertTrue("Subcategories should be ordered by parent name ascending.",
                parentOrder <= 0);
        if (parentOrder == 0) {
            Assert.assertTrue("Subcategories with the same parent should be ordered by ID ascending.",
                    previous.id() <= current.id());
        }
    }

    private record Category020(long id, String name, String parentName) {}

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

    @After("@CAT-API-020")
    public void cleanCategory020Fixture(Scenario scenario) {
        for (int index = category020CreatedIds.size() - 1; index >= 0; index--) {
            long id = category020CreatedIds.get(index);
            Response deleted = apiClient.deleteCategory(id);
            Assert.assertEquals("Could not clean CAT-API-020 category ID " + id,
                    200, deleted.statusCode());
            scenario.log("Cleaned CAT-API-020 category ID " + id);
        }
        category020CreatedIds.clear();
        category020Expected.clear();
        category020Scenario = null;
    }
}
