package stepdefinitions.plants.management;

import api.plants.management.AdminPlantApiClient;
import hooks.plants.management.AdminPlantBrowser;
import pages.plants.management.AdminPlantPage;

import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Collections;

import static org.junit.Assert.*;

public class AdminPlantUiSteps {

    private final AdminPlantApiClient apiClient =
            new AdminPlantApiClient();

    private AdminPlantPage plantPage;

    private String token;
    private String plantName;
    private Integer plantId;


    // Pagination variables

    private int expectedTotalPlants;
    private int expectedTotalPages;

    private final List<Integer> displayedPlantIds =
            new ArrayList<>();

    private final List<Integer> displayedPageCounts =
            new ArrayList<>();


    // Category validation variables

    private Map<String, String> expectedMainCategories;
    private Map<String, String> expectedSubcategories;


    // Add Plant form variables

    private String submittedPlantName;
    private String submittedPrice;
    private String submittedQuantity;
    private String submittedCategoryName;
    private String cleanupSubmittedName;


    // Update Plant variables

    private String updatedPlantPrice;
    private String updatedPlantQuantity;


    // Sold Plant fixture variables

    private Integer soldPlantId;
    private String soldPlantName;


    // =====================================================
    // PREPARE UI TEST DATA
    // =====================================================

    @Given("an admin plant exists with quantity {int} for UI testing")
    public void preparePlantForUiTesting(int quantity) {

        token = apiClient.tokenFor("Admin");

        assertNotNull(
                "Admin token should not be null",
                token
        );

        plantName = "QA PM UI " +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8);

        Map<String, Object> requestBody = Map.of(
                "name", plantName,
                "categoryId", 4,
                "price", new BigDecimal("12.50"),
                "quantity", quantity
        );

        Response response = apiClient.createPlant(
                requestBody,
                token
        );

        if (response.statusCode() == 201) {

            plantId = response.jsonPath()
                    .getObject("data.id", Integer.class);
        }

        assertEquals(
                "Test plant creation failed: " + response.asString(),
                201,
                response.statusCode()
        );

        assertNotNull(
                "Created plant ID is missing",
                plantId
        );

        assertEquals(
                "Test plant quantity is incorrect",
                quantity,
                response.jsonPath().getInt("data.quantity")
        );

        System.out.println("Test plant created: " + plantName);

        System.out.println("Test plant ID: " + plantId);

        System.out.println("Test plant quantity: " + quantity);
    }


    // =====================================================
    // ADMIN UI AUTHENTICATION
    // =====================================================

    @Given("the admin is signed in for plant management UI")
    public void adminLogin() {

        assertNotNull(
                "Chrome browser was not initialized",
                AdminPlantBrowser.driver()
        );

        plantPage = new AdminPlantPage(
                AdminPlantBrowser.driver()
        );

        plantPage.loginAsAdmin();

        System.out.println(
                "Admin logged in successfully"
        );
    }


    // =====================================================
    // REUSABLE PLANTS PAGE VERIFICATION
    // =====================================================

    private void openAndVerifyPlantsPage() {

        plantPage.openPlantsPage();

        assertEquals(
                "Plants page was not displayed",
                "Plants",
                plantPage.getPageTitle()
        );
    }


    // =====================================================
    // OPEN PLANT LIST AND SEARCH TEST PLANT
    // =====================================================

    @When("the admin opens and searches the plant list for the UI test plant")
    public void openAndSearchPlantList() {

        openAndVerifyPlantsPage();

        plantPage.searchPlant(plantName);

        assertEquals(
                "Incorrect plant displayed",
                plantName,
                plantPage.getPlantName(plantId)
        );

        System.out.println("Plant found: " + plantName);
    }


    // =====================================================
    // PM-UI-001 - VERIFY LOW STOCK BADGE AT QUANTITY 4
    // =====================================================

    @Then("the UI test plant should display a Low badge beside quantity {int}")
    public void verifyLowStockBadge(int expectedQuantity) {

        int actualQuantity =
                plantPage.getPlantQuantity(plantId);

        boolean lowBadgeDisplayed =
                plantPage.isLowBadgeDisplayed(plantId);

        System.out.println("Expected quantity: " + expectedQuantity);

        System.out.println("Actual quantity: " + actualQuantity);

        System.out.println("Low badge displayed: " + lowBadgeDisplayed);

        assertEquals(
                "Incorrect plant quantity",
                expectedQuantity,
                actualQuantity
        );

        assertTrue(
                "Low badge should be displayed for quantity "
                        + expectedQuantity,
                lowBadgeDisplayed
        );
    }


    // =====================================================
    // PM-UI-002 - NAVIGATE THROUGH PAGINATED PLANT LIST
    // =====================================================

    @When("the admin navigates through all pages of the plant list")
    public void navigateThroughAllPlantPages() {

        openAndVerifyPlantsPage();

        displayedPlantIds.clear();
        displayedPageCounts.clear();

        expectedTotalPlants =
                plantPage.getDisplayedTotalPlants();

        assertTrue(
                "Precondition failed: At least 21 plants are required",
                expectedTotalPlants >= 21
        );

        int pageSize = 10;

        expectedTotalPages =
                (expectedTotalPlants + pageSize - 1) / pageSize;

        System.out.println(
                "Total plants displayed in UI: " + expectedTotalPlants
        );

        System.out.println(
                "Expected total pages: " + expectedTotalPages
        );

        for (int page = 1; page <= expectedTotalPages; page++) {

            assertEquals(
                    "Incorrect page number displayed",
                    page,
                    plantPage.getCurrentPageNumber()
            );

            List<Integer> pageIds =
                    plantPage.getCurrentPagePlantIds();

            displayedPlantIds.addAll(pageIds);
            displayedPageCounts.add(pageIds.size());

            System.out.println(
                    "Page " + page + " plant IDs: " + pageIds
            );

            System.out.println(
                    "Page " + page + " record count: " + pageIds.size()
            );

            System.out.println(
                    "UI Summary: " + plantPage.getListSummary()
            );

            if (page < expectedTotalPages) {

                assertTrue(
                        "Next page button is unexpectedly unavailable",
                        plantPage.hasNextPage()
                );

                plantPage.goToNextPage();
            }
        }
    }


    // =====================================================
    // PM-UI-002 - VERIFY PAGINATION COMPLETENESS
    // =====================================================

    @Then("the plant list should display all records without skipping or duplicating plants")
    public void verifyPlantPaginationCompleteness() {

        int actualTotalPlants =
                displayedPlantIds.size();

        int uniquePlantCount =
                new HashSet<>(displayedPlantIds).size();

        System.out.println(
                "Expected total plant count: " + expectedTotalPlants
        );

        System.out.println(
                "Actual displayed plant count: " + actualTotalPlants
        );

        System.out.println(
                "Unique plant count: " + uniquePlantCount
        );

        System.out.println(
                "Page record counts: " + displayedPageCounts
        );

        assertEquals(
                "Duplicate plant records found across pages",
                actualTotalPlants,
                uniquePlantCount
        );

        assertEquals(
                "Plant records are missing from the paginated list",
                expectedTotalPlants,
                actualTotalPlants
        );

        for (int i = 0; i < displayedPageCounts.size(); i++) {

            int expectedCount = Math.min(
                    10,
                    expectedTotalPlants - (i * 10)
            );

            assertEquals(
                    "Incorrect record count on page " + (i + 1),
                    expectedCount,
                    displayedPageCounts.get(i).intValue()
            );
        }

        assertFalse(
                "Next button should be disabled on the last page",
                plantPage.hasNextPage()
        );
    }


    // =====================================================
    // PM-UI-003, PM-UI-004 - SEARCH PLANT LIST
    // =====================================================

    @When("the admin searches the plant list using {string}")
    public void searchPlantList(String keyword) {

        openAndVerifyPlantsPage();

        System.out.println("Search keyword: " + keyword);

        plantPage.searchPlant(keyword);
    }


    // =====================================================
    // PM-UI-003 - VERIFY CASE-INSENSITIVE SEARCH
    // =====================================================

    @Then("only the plant {string} should be displayed")
    public void verifyPlantSearchResult(String expectedPlant) {

        List<String> actualPlants =
                plantPage.getDisplayedPlantNames();

        System.out.println(
                "Expected plant: " + expectedPlant
        );

        System.out.println(
                "Displayed plants: " + actualPlants
        );

        assertEquals(
                "Incorrect plant search results",
                List.of(expectedPlant),
                actualPlants
        );

        assertEquals(
                "Incorrect total number of matching plants",
                1,
                plantPage.getDisplayedTotalPlants()
        );

        System.out.println(
                "Case-insensitive search verified successfully"
        );
    }


    // =====================================================
    // PM-UI-004 - VERIFY EMPTY SEARCH RESULTS
    // =====================================================

    @Then("no matching plants should be displayed")
    public void verifyEmptySearchResult() {

        List<String> actualPlants =
                plantPage.getDisplayedPlantNames();

        boolean emptyMessageDisplayed =
                plantPage.isNoPlantsMessageDisplayed();

        System.out.println(
                "Expected number of matching plants: 0"
        );

        System.out.println(
                "Actual number of matching plants: "
                        + actualPlants.size()
        );

        System.out.println(
                "No plants found message displayed: "
                        + emptyMessageDisplayed
        );

        assertTrue(
                "No plant records should be displayed",
                actualPlants.isEmpty()
        );

        assertTrue(
                "No plants found message should be displayed",
                emptyMessageDisplayed
        );

        System.out.println(
                "Empty search result verified successfully"
        );
    }


    // =====================================================
    // PM-UI-005 - FILTER PLANTS BY MAIN CATEGORY
    // =====================================================

    @When("the admin filters the plant list by main category {string}")
    public void filterPlantsByMainCategory(String categoryName) {

        openAndVerifyPlantsPage();

        plantPage.filterByMainCategory(categoryName);

        System.out.println(
                "Selected main category: " + categoryName
        );
    }


    // =====================================================
    // PM-UI-005 - VERIFY FILTERED PLANTS
    // =====================================================

    @Then("all displayed plants should belong to main category {string}")
    public void verifyMainCategoryFilter(String expectedCategory) {

        List<String> actualCategories =
                new ArrayList<>(
                        plantPage.getDisplayedMainCategories()
                );

        assertFalse(
                "No plants were displayed for the selected category",
                actualCategories.isEmpty()
        );

        int totalFilteredPlants =
                plantPage.getDisplayedTotalPlants();

        int totalFilteredPages =
                (totalFilteredPlants + 9) / 10;

        for (int page = 1; page < totalFilteredPages; page++) {

            assertTrue(
                    "Next filtered page is unavailable",
                    plantPage.hasNextPage()
            );

            plantPage.goToNextPage();

            actualCategories.addAll(
                    plantPage.getDisplayedMainCategories()
            );
        }

        System.out.println(
                "Expected main category: " + expectedCategory
        );

        System.out.println(
                "Actual main categories: " + actualCategories
        );

        System.out.println(
                "Number of filtered plants checked: "
                        + actualCategories.size()
        );

        for (String actualCategory : actualCategories) {

            assertEquals(
                    "A plant belongs to an incorrect main category",
                    expectedCategory,
                    actualCategory
            );
        }

        System.out.println(
                "Main category filter verified successfully"
        );
    }


    // =====================================================
    // PM-UI-006 - SORT PLANTS BY PRICE
    // =====================================================

    @When("the admin sorts the plant list by price in ascending order")
    public void sortPlantsByPrice() {

        openAndVerifyPlantsPage();

        plantPage.sortPlantsByPriceAscending();

        System.out.println(
                "Plant list sorted by price in ascending order"
        );
    }


    // =====================================================
    // PM-UI-006 - VERIFY ASCENDING PRICE ORDER
    // =====================================================

    @Then("plant prices should be displayed in ascending order")
    public void verifyAscendingPriceOrder() {

        List<BigDecimal> actualPrices =
                new ArrayList<>(
                        plantPage.getDisplayedPlantPrices()
                );

        int totalPlants =
                plantPage.getDisplayedTotalPlants();

        int totalPages =
                (totalPlants + 9) / 10;

        for (int page = 1; page < totalPages; page++) {

            assertTrue(
                    "Next page is unavailable",
                    plantPage.hasNextPage()
            );

            plantPage.goToNextPage();

            actualPrices.addAll(
                    plantPage.getDisplayedPlantPrices()
            );
        }

        assertTrue(
                "At least two plant prices are required",
                actualPrices.size() >= 2
        );

        assertTrue(
                "At least two different prices are required",
                actualPrices.stream()
                        .map(BigDecimal::stripTrailingZeros)
                        .distinct()
                        .count() >= 2
        );

        List<BigDecimal> expectedPrices =
                new ArrayList<>(actualPrices);

        Collections.sort(expectedPrices);

        System.out.println(
                "Expected ascending prices: " + expectedPrices
        );

        System.out.println(
                "Actual displayed prices: " + actualPrices
        );

        assertEquals(
                "Plant prices are not sorted in ascending order",
                expectedPrices,
                actualPrices
        );

        System.out.println(
                "Ascending price sorting verified successfully"
        );
    }


    // =====================================================
    // PM-UI-007 - OPEN ADD PLANT FORM
    // =====================================================

    @When("the admin opens the Add Plant form to verify categories")
    public void openAddPlantFormForCategoryValidation() {

        openAndVerifyPlantsPage();

        expectedMainCategories =
                plantPage.getMainCategoryOptions();

        expectedSubcategories =
                plantPage.getSubcategoryOptions();

        assertFalse(
                "Main categories must exist for this test",
                expectedMainCategories.isEmpty()
        );

        assertFalse(
                "Subcategories must exist for this test",
                expectedSubcategories.isEmpty()
        );

        System.out.println(
                "Available main categories: " + expectedMainCategories
        );

        System.out.println(
                "Available subcategories: " + expectedSubcategories
        );

        plantPage.openAddPlantForm();

        assertEquals(
                "Add Plant form was not displayed",
                "Add Plant",
                plantPage.getPageTitle()
        );
    }


    // =====================================================
    // PM-UI-007 - VERIFY ONLY SUBCATEGORIES ARE SELECTABLE
    // =====================================================

    @Then("only subcategories should be available in the plant category dropdown")
    public void verifySubcategoryDropdown() {

        Map<String, String> actualCategories =
                plantPage.getAddPlantCategoryOptions();

        System.out.println(
                "Expected subcategories: " + expectedSubcategories
        );

        System.out.println(
                "Actual selectable categories: " + actualCategories
        );

        assertFalse(
                "Category dropdown should contain subcategories",
                actualCategories.isEmpty()
        );

        assertTrue(
                "Main categories must not be selectable",
                Collections.disjoint(
                        expectedMainCategories.keySet(),
                        actualCategories.keySet()
                )
        );

        assertEquals(
                "Category dropdown should contain only the available subcategories",
                expectedSubcategories,
                actualCategories
        );

        System.out.println(
                "Subcategory dropdown verified successfully"
        );
    }


    // =====================================================
    // FIND EXACT TEST PLANT IDS FOR SETUP AND CLEANUP
    // =====================================================

    private List<Integer> findExactTestPlantIds(String name) {

        if (token == null) {

            token = apiClient.tokenFor("Admin");
        }

        Response result = apiClient.listPlants(
                Map.of(
                        "search", name,
                        "page", 1,
                        "size", 100
                ),
                token
        );

        assertEquals(
                "Test data lookup failed",
                200,
                result.statusCode()
        );

        int totalMatches =
                result.jsonPath().getInt("data.totalElements");

        assertTrue(
                "Too many matching records for safe test data lookup",
                totalMatches <= 100
        );

        List<Map<String, Object>> records =
                result.jsonPath().getList("data.content");

        assertEquals(
                "Incomplete test data lookup",
                totalMatches,
                records.size()
        );

        List<Integer> matchingIds =
                new ArrayList<>();

        for (Map<String, Object> record : records) {

            if (name.equalsIgnoreCase(
                    String.valueOf(record.get("name")))) {

                matchingIds.add(
                        ((Number) record.get("id")).intValue()
                );
            }
        }

        return matchingIds;
    }


    // =====================================================
    // PM-UI-008 TO PM-UI-012 AND PM-UI-016
    // SUBMIT ADD PLANT FORM
    // =====================================================

    @When("the admin submits the Add Plant form with {string} name, category {int}, price {string} and quantity {string}")
    public void submitAddPlantForm(
            String nameType,
            int categoryId,
            String price,
            String quantity) {

        submittedPlantName = switch (nameType) {

            case "unique" ->
                    "QA PM Form " +
                            UUID.randomUUID()
                                    .toString()
                                    .substring(0, 8);

            case "short" -> "AB";

            case "duplicate" -> plantName;

            default -> throw new IllegalArgumentException(
                    "Unknown plant name type: " + nameType
            );
        };

        assertNotNull(
                "Submitted plant name is missing",
                submittedPlantName
        );

        List<Integer> existingIds =
                findExactTestPlantIds(submittedPlantName);

        if ("duplicate".equals(nameType)) {

            assertNotNull(
                    "Duplicate name fixture is missing",
                    plantId
            );

            assertEquals(
                    "Unexpected duplicate test data",
                    List.of(plantId),
                    existingIds
            );

        } else {

            assertTrue(
                    "Test plant name already exists: "
                            + submittedPlantName,
                    existingIds.isEmpty()
            );
        }

        cleanupSubmittedName = submittedPlantName;

        submittedPrice = price;
        submittedQuantity = quantity;

        openAndVerifyPlantsPage();

        plantPage.openAddPlantForm();

        assertEquals(
                "Add Plant form was not displayed",
                "Add Plant",
                plantPage.getPageTitle()
        );

        submittedCategoryName =
                plantPage.getAddPlantCategoryOptions()
                        .get(String.valueOf(categoryId));

        assertNotNull(
                "Required subcategory is unavailable",
                submittedCategoryName
        );

        System.out.println(
                "Plant name: " + submittedPlantName
        );

        System.out.println(
                "Category: " + submittedCategoryName
        );

        System.out.println(
                "Price: " + submittedPrice
        );

        System.out.println(
                "Quantity: " + submittedQuantity
        );

        plantPage.enterPlantDetails(
                submittedPlantName,
                categoryId,
                submittedPrice,
                submittedQuantity
        );

        plantPage.clickSavePlant();

        plantPage.waitForPlantFormOutcome();
    }


    // =====================================================
    // PM-UI-008 - VERIFY SUCCESSFUL PLANT CREATION
    // =====================================================

    @Then("the new plant should be created successfully through the UI")
    public void verifySuccessfulPlantCreation() {

        assertEquals(
                "The application did not return to the Plants page",
                "/admin/plants",
                plantPage.getCurrentPath()
        );

        String actualMessage =
                plantPage.getSuccessMessage();

        System.out.println(
                "Actual success message: " + actualMessage
        );

        assertEquals(
                "Incorrect success message",
                "Plant created successfully",
                actualMessage
        );

        openAndVerifyPlantsPage();

        plantPage.searchPlant(submittedPlantName);

        assertEquals(
                "Created plant was not displayed",
                List.of(submittedPlantName),
                plantPage.getDisplayedPlantNames()
        );

        List<Integer> matchingIds =
                plantPage.getCurrentPagePlantIds();

        assertEquals(
                "Exactly one created plant should be displayed",
                1,
                matchingIds.size()
        );

        int uiCreatedPlantId =
                matchingIds.get(0);

        assertEquals(
                "Incorrect plant name",
                submittedPlantName,
                plantPage.getPlantName(uiCreatedPlantId)
        );

        assertEquals(
                "Incorrect plant category",
                submittedCategoryName,
                plantPage.getPlantSubcategory(uiCreatedPlantId)
        );

        assertEquals(
                "Incorrect plant price",
                0,
                new BigDecimal(submittedPrice)
                        .compareTo(
                                plantPage.getPlantPrice(uiCreatedPlantId)
                        )
        );

        assertEquals(
                "Incorrect plant quantity",
                Integer.parseInt(submittedQuantity),
                plantPage.getPlantQuantity(uiCreatedPlantId)
        );

        System.out.println(
                "Plant successfully created through Selenium"
        );

        System.out.println(
                "Created plant ID: " + uiCreatedPlantId
        );

        System.out.println(
                "Created plant details verified successfully"
        );
    }


    // =====================================================
    // PM-UI-009 TO PM-UI-012 AND PM-UI-016
    // VERIFY VALIDATION ERRORS
    // =====================================================

    @Then("the Add Plant form should reject the submission with error for {string} as {string}")
    public void verifyAddPlantValidationError(
            String field,
            String expectedMessage) {

        String actualPath =
                plantPage.getCurrentPath();

        System.out.println(
                "Current page: " + actualPath
        );

        assertEquals(
                "Invalid plant submission should not be accepted",
                "/admin/plants/add",
                actualPath
        );

        String actualMessage =
                plantPage.getPlantFormError(field);

        System.out.println(
                "Validation field: " + field
        );

        System.out.println(
                "Expected validation message: " + expectedMessage
        );

        System.out.println(
                "Actual validation message: " + actualMessage
        );

        assertEquals(
                "Incorrect validation error message",
                expectedMessage,
                actualMessage
        );

        System.out.println(
                "Invalid plant submission rejected successfully"
        );
    }


    // =====================================================
    // PM-UI-013 - UPDATE PLANT THROUGH SELENIUM
    // =====================================================

    @When("the admin updates the UI test plant with price {string} and quantity {string}")
    public void updatePlantThroughUi(
            String price,
            String quantity) {

        updatedPlantPrice = price;
        updatedPlantQuantity = quantity;

        openAndSearchPlantList();

        plantPage.openEditPlantForm(plantId);

        assertEquals(
                "Edit Plant form was not displayed",
                "Edit Plant",
                plantPage.getPageTitle()
        );

        System.out.println(
                "Updating plant: " + plantName
        );

        System.out.println(
                "Updated price: " + updatedPlantPrice
        );

        System.out.println(
                "Updated quantity: " + updatedPlantQuantity
        );

        plantPage.updatePlantPriceAndQuantity(
                updatedPlantPrice,
                updatedPlantQuantity
        );

        plantPage.clickSavePlant();

        plantPage.waitForPlantFormOutcome();
    }


    // =====================================================
    // PM-UI-013 - VERIFY SUCCESSFUL PLANT UPDATE
    // =====================================================

    @Then("the plant should be updated successfully through the UI")
    public void verifySuccessfulPlantUpdate() {

        assertEquals(
                "The application did not return to the Plants page",
                "/admin/plants",
                plantPage.getCurrentPath()
        );

        String actualMessage =
                plantPage.getSuccessMessage();

        System.out.println(
                "Actual message: " + actualMessage
        );

        assertEquals(
                "Plant updated successfully",
                actualMessage
        );

        openAndSearchPlantList();

        BigDecimal actualPrice =
                plantPage.getPlantPrice(plantId);

        int actualQuantity =
                plantPage.getPlantQuantity(plantId);

        System.out.println(
                "Actual updated price: " + actualPrice
        );

        System.out.println(
                "Actual updated quantity: " + actualQuantity
        );

        assertEquals(
                "Incorrect updated price",
                0,
                new BigDecimal(updatedPlantPrice)
                        .compareTo(actualPrice)
        );

        assertEquals(
                "Incorrect updated quantity",
                Integer.parseInt(updatedPlantQuantity),
                actualQuantity
        );

        assertEquals(
                "Plant category should remain unchanged",
                "Succulent",
                plantPage.getPlantSubcategory(plantId)
        );

        assertTrue(
                "Low badge should be displayed for quantity 3",
                plantPage.isLowBadgeDisplayed(plantId)
        );

        System.out.println(
                "Updated plant details verified successfully"
        );
    }


    // =====================================================
    // PM-UI-014 - DELETE PLANT WITHOUT SALES RECORDS
    // =====================================================

    @When("the admin deletes the UI test plant through the plant list")
    public void deleteTestPlantThroughUi() {

        openAndSearchPlantList();

        plantPage.clickDeletePlant(plantId);

        String confirmationMessage =
                plantPage.getDeleteConfirmationMessage();

        System.out.println(
                "Confirmation message: " + confirmationMessage
        );

        assertTrue(
                "Delete confirmation should identify the correct plant",
                confirmationMessage.contains(plantName)
        );

        plantPage.confirmPlantDeletion(plantId);
    }


    // =====================================================
    // PM-UI-014 - VERIFY SUCCESSFUL PLANT DELETION
    // =====================================================

    @Then("the plant should be deleted successfully through the UI")
    public void verifySuccessfulPlantDeletion() {

        String actualMessage =
                plantPage.getSuccessMessage();

        System.out.println(
                "Actual message: " + actualMessage
        );

        assertEquals(
                "Plant deleted successfully",
                actualMessage
        );

        openAndVerifyPlantsPage();

        plantPage.searchPlant(plantName);

        assertTrue(
                "The deleted plant is still displayed",
                plantPage.getDisplayedPlantNames().isEmpty()
        );

        assertTrue(
                "No plants found message should be displayed",
                plantPage.isNoPlantsMessageDisplayed()
        );

        System.out.println(
                "Plant deletion verified successfully"
        );

        // The temporary plant has already been deleted

        plantId = null;
    }


    // =====================================================
    // PM-UI-015 - VERIFY EXISTING SOLD PLANT FIXTURE
    // =====================================================

    @Given("the existing UI sold plant has ID {int}")
    public void prepareSoldPlantForUiTesting(int id) {

        soldPlantId = id;
        soldPlantName = "Sold Plant";

        List<Integer> matchingIds =
                findExactTestPlantIds(soldPlantName);

        assertEquals(
                "Required sold plant fixture is unavailable",
                List.of(soldPlantId),
                matchingIds
        );

        openAndVerifyPlantsPage();

        plantPage.searchPlant(soldPlantName);

        assertEquals(
                "Incorrect sold plant fixture",
                soldPlantName,
                plantPage.getPlantName(soldPlantId)
        );

        System.out.println(
                "Sold plant found: " + soldPlantName
        );

        System.out.println(
                "Sold plant ID: " + soldPlantId
        );
    }


    // =====================================================
    // PM-UI-015 - ATTEMPT TO DELETE SOLD PLANT
    // =====================================================

    @When("the admin attempts to delete the sold plant through the UI")
    public void attemptToDeleteSoldPlantThroughUi() {

        plantPage.clickDeletePlant(soldPlantId);

        String confirmationMessage =
                plantPage.getDeleteConfirmationMessage();

        assertTrue(
                "Delete confirmation should identify the sold plant",
                confirmationMessage.contains(soldPlantName)
        );

        System.out.println(
                "Attempting to delete sold plant: "
                        + soldPlantName
        );

        plantPage.confirmPlantDeletion(soldPlantId);
    }


    // =====================================================
    // PM-UI-015 - VERIFY DELETION IS REJECTED
    // =====================================================

    @Then("deletion of the sold plant should be rejected")
    public void verifySoldPlantDeletionRejected() {

        String actualMessage =
                plantPage.getDangerMessage();

        System.out.println(
                "Actual message: " + actualMessage
        );

        assertEquals(
                "Incorrect sold plant deletion response",
                "Plant cannot be deleted because it has sales records.",
                actualMessage
        );

        openAndVerifyPlantsPage();

        plantPage.searchPlant(soldPlantName);

        assertEquals(
                "Sold plant should remain available",
                soldPlantName,
                plantPage.getPlantName(soldPlantId)
        );

        System.out.println(
                "Sold plant deletion was rejected successfully"
        );
    }


    // =====================================================
    // PM-UI-017 - VERIFY LOW STOCK BOUNDARY AT QUANTITY 5
    // =====================================================

    @Then("the UI test plant should not display a Low badge beside quantity {int}")
    public void verifyNoLowStockBadge(int expectedQuantity) {

        int actualQuantity =
                plantPage.getPlantQuantity(plantId);

        boolean lowBadgeDisplayed =
                plantPage.isLowBadgeDisplayed(plantId);

        System.out.println(
                "Expected quantity: " + expectedQuantity
        );

        System.out.println(
                "Actual quantity: " + actualQuantity
        );

        System.out.println(
                "Low badge displayed: " + lowBadgeDisplayed
        );

        assertEquals(
                "Incorrect plant quantity",
                expectedQuantity,
                actualQuantity
        );

        assertFalse(
                "Low badge should not be displayed for quantity "
                        + expectedQuantity,
                lowBadgeDisplayed
        );
    }


    // =====================================================
    // CLEAN UP PLANTS CREATED THROUGH ADD PLANT FORM
    // =====================================================

    @After(value = "@225094B and @ui", order = 110)
    public void cleanupSubmittedPlant() {

        if (cleanupSubmittedName == null) {

            return;
        }

        List<Integer> createdIds =
                findExactTestPlantIds(cleanupSubmittedName);

        for (Integer id : createdIds) {

            Response cleanupResponse =
                    apiClient.deletePlant(id, token);

            assertTrue(
                    "Unable to clean up test plant ID: " + id,
                    cleanupResponse.statusCode() == 200
                            || cleanupResponse.statusCode() == 404
            );

            // Avoid deleting the same fixture again

            if (id.equals(plantId)) {

                plantId = null;
            }

            System.out.println(
                    "Form test plant cleaned up: " + id
            );
        }
    }


    // =====================================================
    // CLEAN UP TEMPORARY TEST DATA
    // =====================================================

    @After(value = "@225094B and @ui", order = 100)
    public void cleanupUiTestData() {

        if (plantId == null) {

            return;
        }

        Response response = apiClient.deletePlant(
                plantId,
                token
        );

        assertTrue(
                "Test plant cleanup failed: " + response.asString(),
                response.statusCode() == 200
                        || response.statusCode() == 404
        );

        System.out.println(
                "UI test plant cleaned up: " + plantId
        );
    }
}