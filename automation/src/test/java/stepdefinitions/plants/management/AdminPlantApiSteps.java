package stepdefinitions.plants.management;

import api.plants.management.AdminPlantApiClient;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;

import static org.junit.Assert.*;

public class AdminPlantApiSteps {

    private final AdminPlantApiClient apiClient =
            new AdminPlantApiClient();

    private String token;
    private Response response;

    private String plantName;
    private int categoryId;
    private BigDecimal price;
    private int quantity;

    private Integer createdPlantId;
    private Integer duplicatePlantId;

    private int soldPlantId;

    private List<Integer> completePlantIds;

    private final List<Integer> paginatedPlantIds =
            new ArrayList<>();

    private final List<Integer> pageRecordCounts =
            new ArrayList<>();

    private int totalPlants;
    private int pageSize;


    // =====================================================
    // ADMIN AUTHENTICATION
    // =====================================================

    @Given("an authenticated admin for plant management")
    public void authenticatedAdmin() {

        token = apiClient.tokenFor("Admin");

        assertNotNull(
                "Admin token must not be null",
                token
        );
    }


    // =====================================================
    // PM-API-001, 003, 004, 005, 016
    // CREATE PLANT
    // =====================================================

    @When("the admin creates a unique plant with category {int}, price {bigdecimal} and quantity {int}")
    public void createPlant(
            int categoryId,
            BigDecimal price,
            int quantity) {

        this.plantName = "QA PM " +
                UUID.randomUUID().toString().substring(0, 8);

        this.categoryId = categoryId;
        this.price = price;
        this.quantity = quantity;

        Map<String, Object> requestBody = Map.of(
                "name", plantName,
                "categoryId", categoryId,
                "price", price,
                "quantity", quantity
        );

        response = apiClient.createPlant(requestBody, token);

        if (response.statusCode() == 201) {

            createdPlantId = response.jsonPath()
                    .getObject("data.id", Integer.class);
        }

        printResponse();
    }


    // =====================================================
    // PM-API-002 - EMPTY PLANT NAME
    // =====================================================

    @When("the admin submits a plant with an empty name")
    public void createPlantWithEmptyName() {

        Map<String, Object> requestBody = Map.of(
                "name", "",
                "categoryId", 4,
                "price", new BigDecimal("12.50"),
                "quantity", 10
        );

        response = apiClient.createPlant(requestBody, token);

        if (response.statusCode() == 201) {

            createdPlantId = response.jsonPath()
                    .getObject("data.id", Integer.class);
        }

        printResponse();
    }


    // =====================================================
    // PLANT CREATION STATUS CODE VERIFICATION
    // =====================================================

    @Then("the admin plant creation status code should be {int}")
    public void verifyStatusCode(int expectedStatus) {

        assertEquals(
                "Unexpected response status code",
                expectedStatus,
                response.statusCode()
        );
    }


    // =====================================================
    // PLANT CREATION MESSAGE VERIFICATION
    // =====================================================

    @Then("the admin plant creation message should be {string}")
    public void verifyMessage(String expectedMessage) {

        assertEquals(
                "Unexpected response message",
                expectedMessage,
                response.jsonPath().getString("message")
        );
    }


    // =====================================================
    // PM-API-001 - VERIFY CREATED PLANT DETAILS
    // =====================================================

    @Then("the created plant details should match the submitted data")
    public void verifyPlantDetails() {

        assertTrue(
                response.jsonPath().getBoolean("success")
        );

        assertNotNull(
                "Created plant ID should not be null",
                createdPlantId
        );

        assertPlantDetails(response);
    }


    // Reusable plant details verification

    private void assertPlantDetails(Response plantResponse) {

        assertEquals(
                "Plant name does not match",
                plantName,
                plantResponse.jsonPath().getString("data.name")
        );

        assertEquals(
                "Category ID does not match",
                categoryId,
                plantResponse.jsonPath().getInt("data.categoryId")
        );

        assertEquals(
                "Plant price does not match",
                price.doubleValue(),
                plantResponse.jsonPath().getDouble("data.price"),
                0.001
        );

        assertEquals(
                "Plant quantity does not match",
                quantity,
                plantResponse.jsonPath().getInt("data.quantity")
        );
    }


    // =====================================================
    // VALIDATION ERROR VERIFICATION
    // =====================================================

    @Then("the admin plant validation error for {string} should be {string}")
    public void verifyValidationError(
            String field,
            String expectedMessage) {

        assertFalse(
                "Invalid plant creation should not succeed",
                response.jsonPath().getBoolean("success")
        );

        assertEquals(
                "Unexpected validation error for " + field,
                expectedMessage,
                response.jsonPath().getString("errors." + field)
        );
    }


    // =====================================================
    // PM-API-006 - PREPARE DUPLICATE PLANT
    // =====================================================

    @Given("the admin has created a plant for duplicate name testing")
    public void prepareDuplicatePlant() {

        createPlant(
                4,
                new BigDecimal("12.50"),
                10
        );

        assertEquals(
                "Test fixture creation failed",
                201,
                response.statusCode()
        );

        assertNotNull(createdPlantId);
    }


    // =====================================================
    // PM-API-006 - ATTEMPT DUPLICATE PLANT NAME
    // =====================================================

    @When("the admin attempts to create the same plant name in uppercase")
    public void createDuplicatePlant() {

        Map<String, Object> requestBody = Map.of(
                "name", plantName.toUpperCase(Locale.ROOT),
                "categoryId", 4,
                "price", 10,
                "quantity", 5
        );

        response = apiClient.createPlant(requestBody, token);

        if (response.statusCode() == 201) {

            duplicatePlantId = response.jsonPath()
                    .getObject("data.id", Integer.class);
        }

        printResponse();
    }


    // =====================================================
    // PM-API-007, 008 - PREPARE USER ROLE
    // =====================================================

    @Given("a {string} role for admin plant API requests")
    public void prepareUserRole(String role) {

        token = apiClient.tokenFor(role);

        if ("Guest".equals(role)) {

            assertNull(
                    "Guest should not have an authentication token",
                    token
            );

        } else {

            assertNotNull(
                    "Authentication token is missing for " + role,
                    token
            );
        }
    }


    // =====================================================
    // PM-API-007, 008 - REQUEST ADMIN PLANT LIST
    // =====================================================

    @When("the user requests the admin plant list")
    public void requestPlantList() {

        response = apiClient.listPlants(
                Map.of(),
                token
        );

        printResponse();
    }


    // =====================================================
    // GENERAL API STATUS VERIFICATION
    // =====================================================

    @Then("the admin plant API status code should be {int}")
    public void verifyApiStatusCode(int expectedStatus) {

        assertEquals(
                "Unexpected API status code",
                expectedStatus,
                response.statusCode()
        );
    }


    // =====================================================
    // GENERAL API ERROR MESSAGE VERIFICATION
    // =====================================================

    @Then("the admin plant API message should be {string}")
    public void verifyApiMessage(String expectedMessage) {

        assertFalse(
                response.jsonPath().getBoolean("success")
        );

        assertEquals(
                "Unexpected API response message",
                expectedMessage,
                response.jsonPath().getString("message")
        );
    }


    // =====================================================
    // PM-API-009 - RETRIEVE PAGINATED PLANT LIST
    // =====================================================

    @When("the admin retrieves the complete plant list and every page of size {int}")
    public void retrievePaginatedPlants(int size) {

        this.pageSize = size;

        paginatedPlantIds.clear();
        pageRecordCounts.clear();

        Response completeResponse = apiClient.listPlants(
                Map.of(
                        "page", 1,
                        "size", 100,
                        "sortBy", "name",
                        "sortDir", "asc"
                ),
                token
        );

        assertEquals(
                200,
                completeResponse.statusCode()
        );

        assertTrue(
                completeResponse.jsonPath().getBoolean("success")
        );

        totalPlants = completeResponse.jsonPath()
                .getInt("data.totalElements");

        completePlantIds = completeResponse.jsonPath()
                .getList("data.content.id", Integer.class);

        assertTrue(
                "Prepare between 21 and 100 plants before pagination testing",
                totalPlants > 20 && totalPlants <= 100
        );

        assertEquals(
                "Complete list count is incorrect",
                totalPlants,
                completePlantIds.size()
        );

        assertEquals(
                "Complete list contains duplicate IDs",
                totalPlants,
                new HashSet<>(completePlantIds).size()
        );

        int totalPages =
                (totalPlants + pageSize - 1) / pageSize;

        System.out.println("Total plants: " + totalPlants);

        System.out.println("Expected pages: " + totalPages);

        System.out.println(
                "Complete plant IDs: " + completePlantIds
        );

        for (int page = 1; page <= totalPages; page++) {

            Response pageResponse = apiClient.listPlants(
                    Map.of(
                            "page", page,
                            "size", pageSize,
                            "sortBy", "name",
                            "sortDir", "asc"
                    ),
                    token
            );

            assertEquals(200, pageResponse.statusCode());

            assertTrue(
                    pageResponse.jsonPath().getBoolean("success")
            );

            assertEquals(
                    page,
                    pageResponse.jsonPath().getInt("data.page")
            );

            assertEquals(
                    pageSize,
                    pageResponse.jsonPath().getInt("data.size")
            );

            assertEquals(
                    totalPlants,
                    pageResponse.jsonPath()
                            .getInt("data.totalElements")
            );

            assertEquals(
                    totalPages,
                    pageResponse.jsonPath()
                            .getInt("data.totalPages")
            );

            List<Integer> pageIds =
                    pageResponse.jsonPath()
                            .getList("data.content.id", Integer.class);

            paginatedPlantIds.addAll(pageIds);

            pageRecordCounts.add(pageIds.size());

            System.out.println(
                    "Page " + page +
                            " returned " + pageIds.size() +
                            " records: " + pageIds
            );
        }
    }


    // =====================================================
    // PM-API-009 - VERIFY PAGINATION COMPLETENESS
    // =====================================================

    @Then("all plant records should appear exactly once across the paginated responses")
    public void verifyAllPaginatedRecords() {

        List<Integer> missingIds =
                new ArrayList<>(completePlantIds);

        missingIds.removeAll(paginatedPlantIds);

        System.out.println(
                "Expected record count: " + totalPlants
        );

        System.out.println(
                "Actual record count: " + paginatedPlantIds.size()
        );

        System.out.println(
                "Missing plant IDs: " + missingIds
        );

        assertEquals(
                "Duplicate plant IDs found",
                paginatedPlantIds.size(),
                new HashSet<>(paginatedPlantIds).size()
        );

        assertEquals(
                "Plant records skipped during pagination. Missing IDs: "
                        + missingIds,
                totalPlants,
                paginatedPlantIds.size()
        );

        assertEquals(
                "Paginated plant IDs do not match the complete list",
                completePlantIds,
                paginatedPlantIds
        );

        for (int i = 0; i < pageRecordCounts.size(); i++) {

            int expectedCount = Math.min(
                    pageSize,
                    totalPlants - (i * pageSize)
            );

            assertEquals(
                    "Incorrect record count on page " + (i + 1),
                    expectedCount,
                    pageRecordCounts.get(i).intValue()
            );
        }
    }


    // =====================================================
    // PM-API-010 - CASE-INSENSITIVE SEARCH
    // =====================================================

    @When("the admin searches for plants using {string}")
    public void searchPlants(String keyword) {

        response = apiClient.listPlants(
                Map.of(
                        "search", keyword,
                        "page", 1,
                        "size", 10
                ),
                token
        );

        printResponse();
    }


    @Then("the plant search should return only {string}")
    public void verifySearchResult(String expectedPlant) {

        assertTrue(
                response.jsonPath().getBoolean("success")
        );

        assertEquals(
                "Unexpected number of matching plants",
                1,
                response.jsonPath().getInt("data.totalElements")
        );

        List<String> plantNames =
                response.jsonPath()
                        .getList("data.content.name", String.class);

        assertEquals(
                List.of(expectedPlant),
                plantNames
        );
    }


    // =====================================================
    // PM-API-011 - RETRIEVE NONEXISTENT PLANT
    // =====================================================

    @When("the admin requests plant ID {int}")
    public void requestPlantById(int id) {

        response = apiClient.getPlantById(id, token);

        printResponse();
    }


    // =====================================================
    // PM-API-012, 013 - PREPARE TEMPORARY TEST PLANT
    // =====================================================

    @Given("the admin has created a plant for modification testing")
    public void preparePlantForModification() {

        createPlant(
                4,
                new BigDecimal("12.50"),
                10
        );

        assertEquals(
                "Test plant creation failed",
                201,
                response.statusCode()
        );

        assertNotNull(
                "Test plant ID is missing",
                createdPlantId
        );
    }


    // =====================================================
    // PM-API-012 - UPDATE PLANT
    // =====================================================

    @When("the admin updates the test plant with price {bigdecimal} and quantity {int}")
    public void updatePlant(
            BigDecimal updatedPrice,
            int updatedQuantity) {

        this.price = updatedPrice;
        this.quantity = updatedQuantity;

        Map<String, Object> requestBody = Map.of(
                "name", plantName,
                "categoryId", categoryId,
                "price", updatedPrice,
                "quantity", updatedQuantity
        );

        response = apiClient.updatePlant(
                createdPlantId,
                requestBody,
                token
        );

        printResponse();
    }


    @Then("the admin plant update message should be {string}")
    public void verifyUpdateMessage(String expectedMessage) {

        assertTrue(
                response.jsonPath().getBoolean("success")
        );

        assertEquals(
                expectedMessage,
                response.jsonPath().getString("message")
        );
    }


    @Then("the updated plant details should match the submitted data")
    public void verifyUpdatedPlant() {

        assertPlantDetails(response);

        assertEquals(
                createdPlantId.intValue(),
                response.jsonPath().getInt("data.id")
        );

        assertEquals(
                "Incorrect low-stock status",
                quantity < 5,
                response.jsonPath().getBoolean("data.lowStock")
        );

        // Verify that the updated data was saved

        Response retrievedPlant = apiClient.getPlantById(
                createdPlantId,
                token
        );

        assertEquals(
                200,
                retrievedPlant.statusCode()
        );

        assertPlantDetails(retrievedPlant);

        assertEquals(
                quantity < 5,
                retrievedPlant.jsonPath()
                        .getBoolean("data.lowStock")
        );
    }


    // =====================================================
    // PM-API-013 - DELETE PLANT WITHOUT SALES
    // =====================================================

    @When("the admin deletes the test plant")
    public void deleteTestPlant() {

        response = apiClient.deletePlant(
                createdPlantId,
                token
        );

        printResponse();
    }


    @Then("the admin plant deletion message should be {string}")
    public void verifyDeletionMessage(String expectedMessage) {

        assertTrue(
                response.jsonPath().getBoolean("success")
        );

        assertEquals(
                expectedMessage,
                response.jsonPath().getString("message")
        );
    }


    @Then("the deleted plant should no longer exist")
    public void verifyDeletedPlant() {

        Response deletedPlantResponse =
                apiClient.getPlantById(
                        createdPlantId,
                        token
                );

        assertEquals(
                "Deleted plant is still accessible",
                404,
                deletedPlantResponse.statusCode()
        );

        assertEquals(
                "Plant not found",
                deletedPlantResponse.jsonPath()
                        .getString("message")
        );

        System.out.println(
                "Deletion verified for plant ID: " + createdPlantId
        );

        createdPlantId = null;
    }


    // =====================================================
    // PM-API-014 - PREPARE PLANT WITH SALES RECORDS
    // =====================================================

    @Given("the existing sold plant has ID {int}")
    public void prepareSoldPlant(int id) {

        soldPlantId = id;

        Response soldPlantResponse =
                apiClient.getPlantById(
                        soldPlantId,
                        token
                );

        assertEquals(
                "The required sold plant does not exist",
                200,
                soldPlantResponse.statusCode()
        );

        assertEquals(
                "Incorrect sold plant fixture",
                "Sold Plant",
                soldPlantResponse.jsonPath()
                        .getString("data.name")
        );
    }


    @When("the admin attempts to delete the existing sold plant")
    public void attemptDeleteSoldPlant() {

        response = apiClient.deletePlant(
                soldPlantId,
                token
        );

        printResponse();
    }


    @Then("the existing sold plant should remain available")
    public void verifySoldPlantStillExists() {

        Response soldPlantResponse =
                apiClient.getPlantById(
                        soldPlantId,
                        token
                );

        assertEquals(
                "Plant with sales records should not be deleted",
                200,
                soldPlantResponse.statusCode()
        );

        assertEquals(
                "Sold Plant",
                soldPlantResponse.jsonPath()
                        .getString("data.name")
        );
    }


    // =====================================================
    // PM-API-015 - NONEXISTENT CATEGORY FILTER
    // =====================================================

    @When("the admin filters plants using category ID {int}")
    public void filterByCategory(int categoryId) {

        response = apiClient.listPlants(
                Map.of("categoryId", categoryId),
                token
        );

        printResponse();
    }


    // =====================================================
    // PM-API-015 - VERIFY EMPTY FILTERED PLANT LIST
    // =====================================================

    @Then("the filtered plant list should be empty")
    public void verifyEmptyFilteredPlantList() {

        assertTrue(
                "Plant list retrieval should be successful",
                response.jsonPath().getBoolean("success")
        );

        assertEquals(
                "Plants retrieved successfully",
                response.jsonPath().getString("message")
        );

        assertTrue(
                "Plant list should be empty",
                response.jsonPath()
                        .getList("data.content").isEmpty()
        );

        assertEquals(
                "Total elements should be zero",
                0,
                response.jsonPath()
                        .getInt("data.totalElements")
        );

        assertEquals(
                "Total pages should be zero",
                0,
                response.jsonPath()
                        .getInt("data.totalPages")
        );
    }


    // =====================================================
    // REUSABLE RESPONSE LOGGING
    // =====================================================

    private void printResponse() {

        System.out.println(
                "Status code: " + response.statusCode()
        );

        System.out.println(
                "Response body: " + response.asPrettyString()
        );
    }


    // =====================================================
    // TEST DATA CLEANUP
    // =====================================================

    @After("@plantManagement and @api")
    public void cleanupCreatedPlant() {

        List<String> cleanupFailures = new ArrayList<>();

        if (duplicatePlantId != null &&
                !duplicatePlantId.equals(createdPlantId)) {

            cleanupTestPlant(
                    duplicatePlantId,
                    cleanupFailures
            );
        }

        if (createdPlantId != null) {

            cleanupTestPlant(
                    createdPlantId,
                    cleanupFailures
            );
        }

        assertTrue(
                "Test data cleanup failed: " + cleanupFailures,
                cleanupFailures.isEmpty()
        );
    }


    private void cleanupTestPlant(
            int plantId,
            List<String> cleanupFailures) {

        Response cleanupResponse =
                apiClient.deletePlant(plantId, token);

        if (cleanupResponse.statusCode() == 200 ||
                cleanupResponse.statusCode() == 404) {

            System.out.println(
                    "Test plant removed or already absent: " + plantId
            );

        } else {

            cleanupFailures.add(
                    "Could not clean up plant " + plantId +
                            ": status code " +
                            cleanupResponse.statusCode()
            );
        }
    }
}