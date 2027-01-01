
package stepdefinitions.clients;

import api.clients.ClientPurchaseApiClient;
import api.plants.PlantStockFixture;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;
import utils.clients.ClientDatabaseUtils;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;
import static utils.plants.PlantStoreConfig.CLIENT_USER;

public class ClientPurchaseApiSteps {

    private final ClientPurchaseApiClient api =
            new ClientPurchaseApiClient();

    private PlantStockFixture fixture;

    private String token;
    private Response response;

    private int initialSaleCount;
    private int requestedQuantity;

    private BigDecimal unitPrice;

    private long latestPurchaseId;

    private Set<Long> expectedPurchaseIds;
    private List<Long> returnedPurchaseIds;

    // -------------------------------
    // Preconditions
    // -------------------------------

    @Given("a purchase test plant exists with stock {int}")
    public void createTestPlant(int stock)
            throws SQLException {

        fixture = new PlantStockFixture();

        fixture.create("Purchase Test", stock);

        assertEquals(
                "Incorrect initial database stock",
                stock,
                ClientDatabaseUtils.getPlantStock(fixture.id())
        );

        initialSaleCount =
                ClientDatabaseUtils.countPurchasesForPlant(
                        fixture.id()
                );

        assertEquals(
                "New test plant should have no sales",
                0,
                initialSaleCount
        );

        Response buyInfo = api.getBuyInfo(
                fixture.id(),
                api.tokenFor("Client")
        );

        buyInfo.then().statusCode(200);

        unitPrice = new BigDecimal(
                buyInfo.jsonPath()
                        .getString("data.unitPrice")
        );
    }

    @Given("the purchase API requester is {string}")
    public void configureRequester(String role) {

        token = api.tokenFor(role);
    }

    // -------------------------------
    // Purchase requests
    // -------------------------------

    @When("the requester purchases {int} unit(s) of the test plant")
    public void submitPurchase(int quantity) {

        requestedQuantity = quantity;

        response = api.purchase(
                fixture.id(),
                quantity,
                token
        );
    }

    // -------------------------------
    // Response assertions
    // -------------------------------

    @Then("the purchase response status should be {int}")
    public void verifyStatus(int expectedStatus) {

        assertNotNull("No API response received", response);

        assertEquals(
                "Unexpected response: " + response.asString(),
                expectedStatus,
                response.statusCode()
        );
    }

    @Then("the purchase response success should be true")
    public void verifySuccessTrue() {

        assertEquals(
                Boolean.TRUE,
                response.jsonPath().get("success")
        );
    }

    @Then("the purchase response success should be false")
    public void verifySuccessFalse() {

        assertEquals(
                Boolean.FALSE,
                response.jsonPath().get("success")
        );
    }

    @Then("the purchase response message should be {string}")
    public void verifyMessage(String expectedMessage) {

        assertEquals(
                expectedMessage,
                response.jsonPath().getString("message")
        );
    }

    @Then("the purchase error for {string} should be {string}")
    public void verifyFieldError(
            String field,
            String expectedMessage) {

        assertEquals(
                expectedMessage,
                response.jsonPath()
                        .getString("errors." + field)
        );
    }

    // -------------------------------
    // Successful purchase verification
    // -------------------------------

    @Then("the purchase response should contain the correct purchase details")
    public void verifyPurchaseDetails() {

        latestPurchaseId =
                response.jsonPath().getLong("data.id");

        assertTrue(
                "Purchase ID must be positive",
                latestPurchaseId > 0
        );

        assertEquals(
                fixture.id(),
                response.jsonPath().getInt("data.plantId")
        );

        assertEquals(
                fixture.name(),
                response.jsonPath().getString("data.plantName")
        );

        assertEquals(
                requestedQuantity,
                response.jsonPath().getInt("data.quantity")
        );

        BigDecimal actualUnitPrice = new BigDecimal(
                response.jsonPath().getString("data.unitPrice")
        );

        BigDecimal actualTotalPrice = new BigDecimal(
                response.jsonPath().getString("data.totalPrice")
        );

        BigDecimal expectedTotalPrice =
                unitPrice.multiply(
                        BigDecimal.valueOf(requestedQuantity)
                );

        assertEquals(
                "Incorrect unit price",
                0,
                unitPrice.compareTo(actualUnitPrice)
        );

        assertEquals(
                "Incorrect total price",
                0,
                expectedTotalPrice.compareTo(actualTotalPrice)
        );

        String purchaseDate =
                response.jsonPath().getString("data.purchaseDate");

        assertNotNull(
                "Purchase date is missing",
                purchaseDate
        );

        assertTrue(
                "Purchase date must use UTC format",
                purchaseDate.endsWith("Z")
        );

        Instant.parse(purchaseDate);
    }

    @Then("the new purchase should appear in the client's purchase history")
    public void verifyNewPurchaseInHistory()
            throws SQLException {

        List<Long> purchaseIds = retrieveAllPurchaseIds();

        assertTrue(
                "New purchase missing from purchase history",
                purchaseIds.contains(latestPurchaseId)
        );

        int clientId =
                ClientDatabaseUtils.getClientId(CLIENT_USER);

        assertTrue(
                "Purchase is not assigned to the authenticated client",
                ClientDatabaseUtils
                        .getPurchaseIdsForClient(clientId)
                        .contains(latestPurchaseId)
        );

        assertEquals(
                "Incorrect number of sales created",
                initialSaleCount + 1,
                ClientDatabaseUtils.countPurchasesForPlant(
                        fixture.id()
                )
        );
    }

    // -------------------------------
    // Database verification
    // -------------------------------

    @Then("the test plant stock should be {int}")
    public void verifyStock(int expectedStock)
            throws SQLException {

        int actualDatabaseStock =
                ClientDatabaseUtils.getPlantStock(
                        fixture.id()
                );

        Response buyInfo = api.getBuyInfo(
                fixture.id(),
                api.tokenFor("Client")
        );

        buyInfo.then().statusCode(200);

        int actualApiStock =
                buyInfo.jsonPath()
                        .getInt("data.availableStock");

        assertEquals(
                "Database stock is incorrect",
                expectedStock,
                actualDatabaseStock
        );

        assertEquals(
                "API stock is incorrect",
                expectedStock,
                actualApiStock
        );
    }

    @Then("no new sale should exist for the test plant")
    public void verifyNoNewSale()
            throws SQLException {

        assertEquals(
                "Rejected purchase created a sale",
                initialSaleCount,
                ClientDatabaseUtils.countPurchasesForPlant(
                        fixture.id()
                )
        );
    }

    // -------------------------------
    // Purchase history and sorting
    // -------------------------------

    @Given("the client has purchased {int} unit followed by {int} units of the test plant")
    public void createTwoPurchases(
            int firstQuantity,
            int secondQuantity) {

        Response firstPurchase = api.purchase(
                fixture.id(),
                firstQuantity,
                token
        );

        firstPurchase.then().statusCode(201);

        Response secondPurchase = api.purchase(
                fixture.id(),
                secondQuantity,
                token
        );

        secondPurchase.then().statusCode(201);

        latestPurchaseId =
                secondPurchase.jsonPath()
                        .getLong("data.id");
    }

    @When("the client retrieves purchase history without query parameters")
    public void retrieveDefaultHistory() {

        response = api.getPurchases(token);
    }

    @Then("the newest test purchase should appear first with quantity {int}")
    public void verifyNewestPurchase(int expectedQuantity) {

        List<?> purchases =
                response.jsonPath().getList("data.content");

        assertNotNull("Purchase history is missing", purchases);

        assertFalse(
                "Purchase history should not be empty",
                purchases.isEmpty()
        );

        assertEquals(
                "Newest purchase is not first",
                latestPurchaseId,
                response.jsonPath()
                        .getLong("data.content[0].id")
        );

        assertEquals(
                "Incorrect newest purchase quantity",
                expectedQuantity,
                response.jsonPath()
                        .getInt("data.content[0].quantity")
        );
    }

    @Then("the purchase history should be sorted by purchase date descending")
    public void verifyDescendingOrder() {

        List<String> dates = response.jsonPath()
                .getList("data.content.purchaseDate");

        assertNotNull("Purchase dates are missing", dates);

        assertTrue(
                "At least two purchases are required",
                dates.size() >= 2
        );

        for (int i = 0; i < dates.size() - 1; i++) {

            Instant current = Instant.parse(dates.get(i));

            Instant next = Instant.parse(dates.get(i + 1));

            assertFalse(
                    "Incorrect purchase date order at index " + i,
                    current.isBefore(next)
            );
        }
    }

    // -------------------------------
    // Pagination
    // -------------------------------

    @When("the client retrieves purchase history with page {int} and size {int}")
    public void retrievePaginatedHistory(
            int page,
            int size) {

        response = api.getPurchases(page, size, token);
    }

    private List<Long> retrieveAllPurchaseIds() {

        List<Long> purchaseIds = new ArrayList<>();

        int page = 1;

        while (true) {

            Response pageResponse =
                    api.getPurchases(page, 100, token);

            pageResponse.then().statusCode(200);

            assertTrue(
                    "Purchase history request failed",
                    pageResponse.jsonPath()
                            .getBoolean("success")
            );

            List<Long> ids = pageResponse.jsonPath()
                    .getList("data.content.id", Long.class);

            assertNotNull("Purchase IDs are missing", ids);

            purchaseIds.addAll(ids);

            int totalPages = pageResponse.jsonPath()
                    .getInt("data.totalPages");

            if (pageResponse.jsonPath().getBoolean("data.last")
                    || page >= totalPages) {

                break;
            }

            page++;
        }

        return purchaseIds;
    }

    // -------------------------------
    // Purchase ownership
    // -------------------------------

    @Given("purchase records belonging to another client exist in the database")
    public void verifyOtherClientPurchasesExist()
            throws SQLException {

        int clientId =
                ClientDatabaseUtils.getClientId(CLIENT_USER);

        expectedPurchaseIds =
                ClientDatabaseUtils.getPurchaseIdsForClient(
                        clientId
                );

        String sql = """
                SELECT COUNT(*)
                FROM sales
                WHERE customer_id IS NOT NULL
                AND customer_id <> ?
                """;

        try (var connection =
                     ClientDatabaseUtils.getConnection();

             var statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, clientId);

            try (var result = statement.executeQuery()) {

                assertTrue(result.next());

                assertTrue(
                        "Test precondition not met: "
                                + "another client must have purchases",
                        result.getInt(1) > 0
                );
            }
        }
    }

    @When("the client retrieves all pages of purchase history")
    public void retrieveAllHistoryPages() {

        response = api.getPurchases(1, 100, token);

        returnedPurchaseIds = retrieveAllPurchaseIds();
    }

    @Then("all returned purchase IDs should belong to the authenticated client")
    public void verifyPurchaseOwnership() {

        Set<Long> unauthorizedIds =
                new HashSet<>(returnedPurchaseIds);

        unauthorizedIds.removeAll(expectedPurchaseIds);

        assertTrue(
                "Unauthorized purchase IDs returned: "
                        + unauthorizedIds,
                unauthorizedIds.isEmpty()
        );
    }

    @Then("the returned purchase IDs should match the client's database purchase IDs")
    public void verifyCompletePurchaseHistory() {

        Set<Long> actualIds =
                new HashSet<>(returnedPurchaseIds);

        assertEquals(
                "Duplicate purchases returned",
                actualIds.size(),
                returnedPurchaseIds.size()
        );

        assertEquals(
                "API purchase IDs do not match database ownership",
                expectedPurchaseIds,
                actualIds
        );
    }

    // -------------------------------
    // Test data cleanup
    // -------------------------------

    @After(value = "@224157N and @clientPurchases and @api and @writes",
            order = 100)
    public void cleanUpTestPlant()
            throws SQLException {

        if (fixture == null) {
            return;
        }

        int sales =
                ClientDatabaseUtils.countPurchasesForPlant(
                        fixture.id()
                );

        if (sales == 0) {

            fixture.removeUnsoldRecords();
        }
    }
}
