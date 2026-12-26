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
import pages.categories.AdminCategoryListPage.CategoryRow;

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
    private final Set<String> sortFixtureCategoryNames = new HashSet<>();
    private Integer categoryCountBeforeFormSubmission;
    private Long pendingDeleteCategoryId;
    private List<Long> defaultCategoryIdsBeforeReset;
    private List<String> defaultCategoryNamesBeforeReset;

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

    @Given("no category matches search term {string}")
    public void noCategoryMatchesSearchTerm(String searchTerm) {
        Response results = apiClient.getCategoryList(Map.of("search", searchTerm, "size", 100));
        Assert.assertEquals("Could not verify the empty-search precondition.", 200,
                results.statusCode());
        Assert.assertTrue("Search term " + searchTerm + " unexpectedly matched categories.",
                results.jsonPath().<String>getList("data.content.name").isEmpty());
    }

    @Given("no category named {string} exists")
    public void noCategoryNamedExists(String name) {
        Response results = apiClient.getCategoryList(Map.of("search", name, "size", 100));
        Assert.assertEquals("Could not verify category name availability.", 200,
                results.statusCode());
        List<String> existingNames = results.jsonPath()
                .getList("data.content.name", String.class);
        Assert.assertFalse("Category " + name + " already exists.",
                existingNames.stream().anyMatch(name::equalsIgnoreCase));
    }

    @Given("the category count is recorded")
    public void recordCategoryCount() {
        Response categories = apiClient.getCategoryList(Map.of("size", 100));
        Assert.assertEquals(200, categories.statusCode());
        categoryCountBeforeFormSubmission = categories.jsonPath().getInt("data.totalElements");
    }

    @Given("a main category named {string} is available for the UI")
    public void ensureMainCategoryAvailableForUi(String name) {
        if (findCategoryId(name, null) == null) {
            createTrackedCategory(name, null);
        }
    }

    @Given("a main category named {string} is created as an edit fixture")
    public void createMainCategoryAsEditFixture(String name) {
        Assert.assertNull("Main category " + name + " must not pre-exist.",
                findCategoryId(name, null));
        createTrackedCategory(name, null);
    }

    @Given("a main category named {string} is created as a delete fixture")
    public void createMainCategoryAsDeleteFixture(String name) {
        Assert.assertNull("Main category " + name + " must not pre-exist.",
                findCategoryId(name, null));
        createTrackedCategory(name, null);
    }

    @Given("subcategory {string} is created under {string} as a deletion-blocked fixture")
    public void createSubcategoryAsDeletionBlockedFixture(String name, String parentName) {
        Long parentId = findCategoryId(parentName, null);
        Assert.assertNotNull("Main category " + parentName + " must exist.", parentId);
        Assert.assertNull("Subcategory " + name + " must not pre-exist under " + parentName + ".",
                findCategoryId(name, parentId));
        createTrackedCategory(name, parentId);
    }

    @When("the admin opens the category list")
    public void openCategoryList() {
        categoryList.signInAndOpenCategoryList();
    }

    @When("the admin searches for category {string}")
    public void searchForCategory(String searchTerm) {
        categoryList.searchCategories(searchTerm);
    }

    @When("the admin records the default category list")
    public void recordDefaultCategoryList() {
        defaultCategoryIdsBeforeReset = categoryList.firstPageCategoryIds();
        defaultCategoryNamesBeforeReset = categoryList.categoryNames();
    }

    @When("the admin clicks Reset on the category list")
    public void clickCategoryListReset() {
        categoryList.clickResetFilters();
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

    @Then("the category search keyword is {string}")
    public void categorySearchKeywordIs(String expectedKeyword) {
        Assert.assertEquals(expectedKeyword, categoryList.searchKeyword());
    }

    @Then("the category search keyword is empty")
    public void categorySearchKeywordIsEmpty() {
        Assert.assertEquals("", categoryList.searchKeyword());
    }

    @Then("the default category list is restored")
    public void defaultCategoryListIsRestored() {
        Assert.assertNotNull("Record the default category IDs before searching.",
                defaultCategoryIdsBeforeReset);
        Assert.assertEquals(defaultCategoryNamesBeforeReset, categoryList.categoryNames());
        Assert.assertEquals(defaultCategoryIdsBeforeReset, categoryList.firstPageCategoryIds());
        Assert.assertEquals("", categoryList.parentFilterValue());
        Assert.assertNull("Reset should remove non-default query parameters.",
                categoryList.queryString());
        Assert.assertEquals("ascending", categoryList.idSortOrder());
    }

    @Then("the category list shows the empty message {string}")
    public void categoryListShowsEmptyMessage(String expectedMessage) {
        Assert.assertTrue("An empty category search should display no category rows.",
                categoryList.categoryNames().isEmpty());
        Assert.assertEquals(expectedMessage, categoryList.emptyMessage());
    }

    @When("the admin opens the Add Category form")
    public void openAddCategoryForm() {
        categoryList.openAddCategoryForm();
    }

    @When("the admin opens the edit page for category ID {long}")
    public void openEditPageForCategoryId(long id) {
        categoryList.openEditCategory(id);
    }

    @When("the admin creates main category {string} through the UI")
    public void createMainCategoryThroughUi(String name) {
        categoryList.openAddCategoryForm();
        categoryList.submitCategory(name, null);
        trackCreatedCategory(name, null);
    }

    @When("the admin creates subcategory {string} under {string} through the UI")
    public void createSubcategoryThroughUi(String name, String parentName) {
        Long parentId = findCategoryId(parentName, null);
        Assert.assertNotNull("Main category " + parentName + " must exist.", parentId);
        categoryList.openAddCategoryForm();
        categoryList.submitCategory(name, parentName);
        trackCreatedCategory(name, parentId);
    }

    @When("the admin edits category {string} to {string} through the UI")
    public void editCategoryThroughUi(String existingName, String updatedName) {
        categoryList.editCategory(existingName, updatedName);
    }

    @When("the admin requests deletion of category {string}")
    public void requestDeletionOfCategory(String name) {
        pendingDeleteCategoryId = categoryList.requestCategoryDeletion(name);
        Assert.assertTrue("Only scenario-created categories may be deleted.",
                createdCategoryIds.contains(pendingDeleteCategoryId));
    }

    @When("the admin submits the Add Category form with an empty name")
    public void submitAddCategoryFormWithEmptyName() {
        categoryList.openAddCategoryForm();
        categoryList.submitCategoryForm("", null);
    }

    @When("the admin submits the Add Category form with name {string}")
    public void submitAddCategoryFormWithName(String name) {
        categoryList.openAddCategoryForm();
        categoryList.submitCategoryForm(name, null);
    }

    @Then("the Parent Category dropdown lists only main categories")
    public void parentCategoryDropdownListsOnlyMainCategories() {
        Response categories = apiClient.getCategoryList(Map.of("size", 100));
        Assert.assertEquals(200, categories.statusCode());
        List<String> names = categories.jsonPath()
                .getList("data.content.name", String.class);
        List<Integer> parentIds = categories.jsonPath()
                .getList("data.content.parentId", Integer.class);
        Set<String> expectedMainCategories = new HashSet<>();
        for (int index = 0; index < names.size(); index++) {
            if (parentIds.get(index) == null) {
                expectedMainCategories.add(names.get(index));
            }
        }

        Set<String> actualOptions = new HashSet<>(categoryList.parentCategoryOptions());
        actualOptions.remove("None (main category)");
        Assert.assertEquals(expectedMainCategories, actualOptions);
    }

    @Then("the Parent Category dropdown includes {string} and {string} but not {string} or {string}")
    public void parentDropdownContainsMainCategoriesOnly(
            String firstMain, String secondMain, String firstSubcategory, String secondSubcategory) {
        List<String> options = categoryList.parentCategoryOptions();
        Assert.assertTrue(options.contains(firstMain));
        Assert.assertTrue(options.contains(secondMain));
        Assert.assertFalse(options.contains(firstSubcategory));
        Assert.assertFalse(options.contains(secondSubcategory));
    }

    @Then("the category creation message confirms success")
    public void categoryCreationMessageConfirmsSuccess() {
        Assert.assertTrue("Expected the category creation success message.",
                categoryList.pageAlertMessage().contains("Category created successfully"));
    }

    @Then("the category update message confirms success")
    public void categoryUpdateMessageConfirmsSuccess() {
        Assert.assertEquals("Category updated successfully", categoryList.pageAlertMessage());
    }

    @Then("the deletion confirmation prompt is {string}")
    public void deletionConfirmationPromptIs(String expectedMessage) {
        Assert.assertEquals(expectedMessage, categoryList.deletionConfirmationMessage());
    }

    @When("the admin confirms the deletion")
    public void confirmCategoryDeletion() {
        categoryList.confirmCategoryDeletion();
    }

    @Then("the category deletion message is {string}")
    public void categoryDeletionMessageIs(String expectedMessage) {
        Assert.assertEquals(expectedMessage, categoryList.pageAlertMessage());
        Assert.assertNotNull("Request deletion of the test category before confirming.",
                pendingDeleteCategoryId);
        createdCategoryIds.remove(pendingDeleteCategoryId);
    }

    @Then("the category deletion is blocked with message {string}")
    public void categoryDeletionIsBlockedWithMessage(String expectedMessage) {
        Assert.assertEquals(expectedMessage, categoryList.pageAlertMessage());
    }

    @Then("category {string} and subcategory {string} remain listed")
    public void categoryAndSubcategoryRemainListed(String parentName, String childName) {
        categoryList.searchCategories(parentName);
        Assert.assertTrue("The main category should remain after deletion is blocked.",
                categoryList.categoryNames().contains(parentName));
        Assert.assertEquals("—", categoryList.parentNameForCategory(parentName));

        categoryList.searchCategories(childName);
        Assert.assertTrue("The subcategory should remain after deletion is blocked.",
                categoryList.categoryNames().contains(childName));
        Assert.assertEquals(parentName, categoryList.parentNameForCategory(childName));
    }

    @Then("main category {string} is listed without a parent")
    public void mainCategoryIsListedWithoutParent(String name) {
        categoryList.searchCategories(name);
        Assert.assertTrue("Expected the new main category in the list.",
                categoryList.categoryNames().contains(name));
        Assert.assertEquals("—", categoryList.parentNameForCategory(name));
    }

    @Then("subcategory {string} is listed under parent {string}")
    public void subcategoryIsListedUnderParent(String name, String parentName) {
        categoryList.searchCategories(name);
        Assert.assertTrue("Expected subcategory " + name + " in the list.",
                categoryList.categoryNames().contains(name));
        Assert.assertEquals(parentName, categoryList.parentNameForCategory(name));
    }

    @Then("the category list contains {string} and not {string}")
    public void categoryListContainsAndNot(String includedName, String excludedName) {
        categoryList.searchCategories(includedName);
        List<String> names = categoryList.categoryNames();
        Assert.assertTrue("Expected category " + includedName + " in " + names + ".",
                names.contains(includedName));
        Assert.assertFalse("Did not expect category " + excludedName + " in " + names + ".",
                names.contains(excludedName));
    }

    @Then("the category list does not contain {string}")
    public void categoryListDoesNotContain(String name) {
        categoryList.searchCategories(name);
        Assert.assertTrue("Category " + name + " should not be listed.",
                categoryList.categoryNames().isEmpty());
        Assert.assertEquals("No category found", categoryList.emptyMessage());
    }

    @Then("the category name validation message is {string}")
    public void categoryNameValidationMessageIs(String expectedMessage) {
        Assert.assertEquals(expectedMessage, categoryList.categoryNameValidationMessage());
    }

    @Then("the category not found message is {string}")
    public void categoryNotFoundMessageIs(String expectedMessage) {
        Assert.assertEquals(expectedMessage, categoryList.categoryNotFoundMessage());
    }

    @Then("the category count is unchanged")
    public void categoryCountIsUnchanged() {
        Assert.assertNotNull("Record the category count before submitting the form.",
                categoryCountBeforeFormSubmission);
        Response categories = apiClient.getCategoryList(Map.of("size", 100));
        Assert.assertEquals(200, categories.statusCode());
        Assert.assertEquals(categoryCountBeforeFormSubmission.intValue(),
                categories.jsonPath().getInt("data.totalElements"));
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

    @Given("categories with different parents and children exist for sorting")
    public void createParentSortFixture() {
        Response existing = apiClient.getCategoryList(Map.of("size", 100));
        Assert.assertEquals(200, existing.statusCode());
        Set<String> normalizedNames = new HashSet<>();
        existing.jsonPath().<String>getList("data.content.name")
                .forEach(name -> normalizedNames.add(name.toLowerCase(Locale.ROOT)));

        String parentA = uniqueCategoryName(normalizedNames, "A");
        String parentZ = uniqueCategoryName(normalizedNames, "Z");
        long parentAId = createCategoryFixture(parentA, null);
        long parentZId = createCategoryFixture(parentZ, null);
        createCategoryFixture(uniqueCategoryName(normalizedNames, "C"), parentAId);
        createCategoryFixture(uniqueCategoryName(normalizedNames, "D"), parentZId);
    }

    @When("the admin opens the category list with all rows")
    public void openCategoryListWithAllRows() {
        categoryList.signInAndOpenCategoryList(100);
    }

    @When("the admin sorts categories by parent descending in the UI")
    public void sortCategoriesByParentDescending() {
        categoryList.sortByParentDescending();
    }

    @Then("subcategories are sorted by parent descending and main categories are last")
    public void subcategoriesAreSortedByParentDescendingAndMainCategoriesAreLast() {
        List<CategoryRow> actual = categoryList.displayedCategories();
        Set<String> actualNames = actual.stream().map(CategoryRow::name)
                .collect(java.util.stream.Collectors.toSet());
        Assert.assertTrue("The sorting fixtures should be visible in the category list.",
                actualNames.containsAll(sortFixtureCategoryNames));
        Assert.assertFalse("The category list should include subcategories.",
                actual.stream().noneMatch(row -> row.parentName() != null));

        boolean foundMainCategory = false;
        String previousParent = null;
        for (CategoryRow row : actual) {
            if (row.parentName() == null) {
                foundMainCategory = true;
                continue;
            }
            Assert.assertFalse("Subcategories should appear before main categories.",
                    foundMainCategory);
            if (previousParent != null) {
                Assert.assertTrue("Subcategories should be ordered by parent name descending.",
                        previousParent.compareToIgnoreCase(row.parentName()) >= 0);
            }
            previousParent = row.parentName();
        }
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

    @After("@CAT-UI-004")
    public void cleanParentSortFixture(Scenario scenario) {
        List<Long> failedCleanupIds = new ArrayList<>();
        for (int index = createdCategoryIds.size() - 1; index >= 0; index--) {
            long id = createdCategoryIds.get(index);
            Response deleted = apiClient.deleteCategory(id);
            scenario.log("Deleted CAT-UI-004 fixture category " + id
                    + " with HTTP " + deleted.statusCode());
            if (deleted.statusCode() != 200) {
                failedCleanupIds.add(id);
            }
        }
        createdCategoryIds.clear();
        Assert.assertTrue("Could not clean CAT-UI-004 fixture category IDs " + failedCleanupIds,
                failedCleanupIds.isEmpty());
    }

    @After("@CAT-UI-007")
    public void cleanCreatedMainCategory(Scenario scenario) {
        List<Long> failedCleanupIds = new ArrayList<>();
        for (int index = createdCategoryIds.size() - 1; index >= 0; index--) {
            long id = createdCategoryIds.get(index);
            Response deleted = apiClient.deleteCategory(id);
            scenario.log("Deleted CAT-UI-007 category " + id
                    + " with HTTP " + deleted.statusCode());
            if (deleted.statusCode() != 200) {
                failedCleanupIds.add(id);
            }
        }
        createdCategoryIds.clear();
        Assert.assertTrue("Could not clean CAT-UI-007 category IDs " + failedCleanupIds,
                failedCleanupIds.isEmpty());
    }

    @After("@CAT-UI-008")
    public void cleanCreatedSubcategory(Scenario scenario) {
        cleanCreatedCategoryIds(scenario, "CAT-UI-008");
    }

    @After("@CAT-UI-012")
    public void cleanEditedCategory(Scenario scenario) {
        cleanCreatedCategoryIds(scenario, "CAT-UI-012");
    }

    @After("@CAT-UI-014")
    public void cleanDeletedCategoryFixture(Scenario scenario) {
        cleanCreatedCategoryIds(scenario, "CAT-UI-014");
    }

    @After("@CAT-UI-015")
    public void cleanDeletionBlockedFixture(Scenario scenario) {
        cleanCreatedCategoryIds(scenario, "CAT-UI-015");
    }

    @After("@CAT-UI-31")
    public void cleanResetFixture(Scenario scenario) {
        cleanCreatedCategoryIds(scenario, "CAT-UI-31");
    }

    private void trackCreatedCategory(String name, Long parentId) {
        Long id = findCategoryId(name, parentId);
        Assert.assertNotNull("Could not find the created category " + name + " for cleanup.", id);
        createdCategoryIds.add(id);
    }

    private Long findCategoryId(String name, Long parentId) {
        Response results = apiClient.getCategoryList(Map.of("search", name, "size", 100));
        Assert.assertEquals("Could not locate category " + name + ".", 200,
                results.statusCode());
        List<String> names = results.jsonPath().getList("data.content.name", String.class);
        List<Integer> parentIds = results.jsonPath().getList("data.content.parentId", Integer.class);
        List<Integer> ids = results.jsonPath().getList("data.content.id", Integer.class);
        for (int index = 0; index < names.size(); index++) {
            Integer actualParentId = parentIds.get(index);
            Long actualParent = actualParentId == null ? null : actualParentId.longValue();
            if (name.equalsIgnoreCase(names.get(index))
                    && java.util.Objects.equals(parentId, actualParent)) {
                return ids.get(index).longValue();
            }
        }
        return null;
    }

    private long createTrackedCategory(String name, Long parentId) {
        Response created = apiClient.createCategory(name, parentId);
        Assert.assertEquals("Could not create category fixture " + name + ".",
                201, created.statusCode());
        Assert.assertTrue(created.jsonPath().getBoolean("success"));
        long id = created.jsonPath().getLong("data.id");
        createdCategoryIds.add(id);
        return id;
    }

    private void cleanCreatedCategoryIds(Scenario scenario, String testCase) {
        List<Long> failedCleanupIds = new ArrayList<>();
        for (int index = createdCategoryIds.size() - 1; index >= 0; index--) {
            long id = createdCategoryIds.get(index);
            Response deleted = apiClient.deleteCategory(id);
            scenario.log("Deleted " + testCase + " fixture category " + id
                    + " with HTTP " + deleted.statusCode());
            if (deleted.statusCode() != 200) {
                failedCleanupIds.add(id);
            }
        }
        createdCategoryIds.clear();
        Assert.assertTrue("Could not clean " + testCase + " category IDs " + failedCleanupIds,
                failedCleanupIds.isEmpty());
    }

    private long createCategoryFixture(String name, Long parentId) {
        long id = createTrackedCategory(name, parentId);
        sortFixtureCategoryNames.add(name);
        return id;
    }

    private String uniqueCategoryName(Set<String> normalizedNames) {
        return uniqueCategoryName(normalizedNames, "UI");
    }

    private String uniqueCategoryName(Set<String> normalizedNames, String prefix) {
        for (int attempt = 0; attempt < 20; attempt++) {
            String name = prefix + UUID.randomUUID().toString()
                    .replace("-", "").substring(0, 6).toUpperCase(Locale.ROOT);
            if (normalizedNames.add(name.toLowerCase(Locale.ROOT))) {
                return name;
            }
        }
        throw new IllegalStateException("Could not generate a unique CAT-UI-001 category name.");
    }
}
