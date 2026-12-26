package stepdefinitions.categories;

import api.CategoryApiClient;
import hooks.plants.PlantBrowser;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.java.Scenario;
import io.restassured.response.Response;
import org.junit.Assert;
import pages.categories.AdminCategoryListPage;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CategoryUiSteps {
    private static final int REQUIRED_CATEGORY_COUNT = 11;

    private final CategoryApiClient apiClient = new CategoryApiClient();
    private final AdminCategoryListPage categoryList =
            new AdminCategoryListPage(PlantBrowser.driver());
    private final List<Long> createdCategoryIds = new ArrayList<>();

    @Given("more than 10 categories exist")
    public void ensureMoreThanTenCategoriesExist() {
        Response initialList = apiClient.getCategoryList(Map.of("size", 100));
        Assert.assertEquals("Could not read categories for the UI fixture.", 200,
                initialList.statusCode());

        int totalCategories = initialList.jsonPath().getInt("data.totalElements");
        List<String> existingNames = initialList.jsonPath()
                .getList("data.content.name", String.class);
        Set<String> normalizedNames = new HashSet<>();
        existingNames.forEach(name -> normalizedNames.add(name.toLowerCase(Locale.ROOT)));

        for (int index = totalCategories; index < REQUIRED_CATEGORY_COUNT; index++) {
            String name = uniqueCategoryName(normalizedNames);
            Response created = apiClient.createCategory(name, null);
            Assert.assertEquals("Could not create UI fixture category " + name + ".",
                    201, created.statusCode());
            Assert.assertTrue(created.jsonPath().getBoolean("success"));
            createdCategoryIds.add(created.jsonPath().getLong("data.id"));
        }

        Response finalList = apiClient.getCategoryList(Map.of("size", 100));
        Assert.assertEquals("Could not verify the category UI fixture.", 200,
                finalList.statusCode());
        Assert.assertTrue("The category list must contain more than 10 categories.",
                finalList.jsonPath().getInt("data.totalElements") > 10);
    }

    @When("the admin opens the category list")
    public void openCategoryList() {
        categoryList.signInAndOpenCategoryList();
    }

    @When("the admin searches for category {string}")
    public void searchForCategory(String searchTerm) {
        categoryList.searchCategories(searchTerm);
    }

    @Then("the first page shows 10 categories")
    public void firstPageShowsTenCategories() {
        Assert.assertEquals(10, categoryList.firstPageCategoryCount());
    }

    @Then("category IDs are sorted in ascending order by default")
    public void categoryIdsAreSortedInAscendingOrderByDefault() {
        Assert.assertEquals("ascending", categoryList.idSortOrder());
        List<Long> actualIds = categoryList.firstPageCategoryIds();
        List<Long> sortedIds = actualIds.stream().sorted().toList();
        Assert.assertEquals("The first-page category IDs should be ascending.",
                sortedIds, actualIds);
    }

    @Then("category pagination is available")
    public void categoryPaginationIsAvailable() {
        Assert.assertTrue("A next-page control should be enabled when more than 10 categories exist.",
                categoryList.nextPageIsAvailable());
    }

    @Then("every category row has Edit and Delete actions")
    public void everyCategoryRowHasEditAndDeleteActions() {
        Assert.assertTrue("Each visible category row should have Edit and Delete actions.",
                categoryList.everyRowHasEditAndDeleteActions());
    }

    @Then("the Add Category button is visible")
    public void addCategoryButtonIsVisible() {
        Assert.assertTrue("The Add Category button should be visible.",
                categoryList.addCategoryButtonIsVisible());
    }

    @Then("the category list contains category {string}")
    public void categoryListContainsCategory(String expectedName) {
        Assert.assertTrue("Expected category " + expectedName + " in "
                        + categoryList.categoryNames() + ".",
                categoryList.categoryNames().contains(expectedName));
    }

    @When("the admin selects parent category {string} in the UI")
    public void filterCategoriesByParent(String parentName) {
        categoryList.filterCategoriesByParent(parentName);
    }

    @Then("only categories {string} and {string} are displayed")
    public void onlyCategoriesAreDisplayed(String firstName, String secondName) {
        List<String> actualNames = categoryList.categoryNames();
        Assert.assertEquals("The parent filter should display only the expected categories.",
                Set.of(firstName, secondName), new HashSet<>(actualNames));
        Assert.assertEquals("The parent filter should not display duplicate category rows.",
                2, actualNames.size());
    }

    @After("@CAT-UI-001")
    public void cleanUiFixture(Scenario scenario) {
        List<Long> failedCleanupIds = new ArrayList<>();
        for (int index = createdCategoryIds.size() - 1; index >= 0; index--) {
            long id = createdCategoryIds.get(index);
            Response deleted = apiClient.deleteCategory(id);
            scenario.log("Deleted CAT-UI-001 fixture category " + id
                    + " with HTTP " + deleted.statusCode());
            if (deleted.statusCode() != 200) {
                failedCleanupIds.add(id);
            }
        }
        createdCategoryIds.clear();
        Assert.assertTrue("Could not clean CAT-UI-001 fixture category IDs " + failedCleanupIds,
                failedCleanupIds.isEmpty());
    }

    private String uniqueCategoryName(Set<String> normalizedNames) {
        for (int attempt = 0; attempt < 20; attempt++) {
            String name = "UI" + UUID.randomUUID().toString()
                    .replace("-", "").substring(0, 6).toUpperCase(Locale.ROOT);
            if (normalizedNames.add(name.toLowerCase(Locale.ROOT))) {
                return name;
            }
        }
        throw new IllegalStateException("Could not generate a unique CAT-UI-001 category name.");
    }
}
