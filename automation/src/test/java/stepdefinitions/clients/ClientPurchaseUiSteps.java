
package stepdefinitions.clients;

import api.clients.ClientAuthApiClient;
import api.clients.ClientPurchaseApiClient;
import api.plants.PlantStockFixture;
import hooks.plants.PlantBrowser;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;
import pages.clients.ClientPurchasesPage;
import utils.clients.ClientDatabaseUtils;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.UUID;

import static org.junit.Assert.*;
import static utils.plants.PlantStoreConfig.*;

public class ClientPurchaseUiSteps {

    private final ClientPurchaseApiClient api =
            new ClientPurchaseApiClient();

    private final ClientAuthApiClient authApi =
            new ClientAuthApiClient();

    private PlantStockFixture fixture;

    private BigDecimal unitPrice;

    private long purchaseId;

    private int purchasedQuantity;

    private String purchaseTimestamp;

    private String newUsername;

    private final String newPassword = "Secret@123";

    private Set<Long> previousPurchaseIds;

    private ClientPurchasesPage page() {

        return new ClientPurchasesPage(
                PlantBrowser.driver()
        );
    }

    // -------------------------------
    // Authentication
    // -------------------------------

    @Given("the purchase UI visitor is not authenticated")
    public void unauthenticatedVisitor() {

        page().open("/client/login");

        PlantBrowser.driver()
                .manage().deleteAllCookies();

        ((org.openqa.selenium.JavascriptExecutor)
                PlantBrowser.driver()).executeScript(
                "localStorage.clear(); sessionStorage.clear();"
        );
    }

    @Given("the purchase UI client is logged in")
    public void loginClient() {

        page().open("/client/login");

        page().signIn();

        assertEquals(
                "Incorrect authenticated client",
                CLIENT_USER,
                page().signedInUser()
        );
    }

    @When("the visitor opens the My Purchases page")
    public void openPurchases() {

        page().openPurchases();
    }

    @Then("the purchase UI visitor should be redirected to login")
    public void verifyGuestRedirect() {

        page().waitForPath("/client/login");

        assertEquals(
                "/client/login",
                page().path()
        );
    }

    // -------------------------------
    // Test plant fixture
    // -------------------------------

    @Given("a purchase UI test plant exists with stock {int}")
    public void createTestPlant(int stock)
            throws SQLException {

        fixture = new PlantStockFixture();

        fixture.create("UI Purchase Test", stock);

        assertEquals(
                stock,
                ClientDatabaseUtils.getPlantStock(
                        fixture.id()
                )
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

    @Given("the client has completed an API purchase of {int} unit(s)")
    public void createApiPurchase(int quantity) {

        Response response = api.purchase(
                fixture.id(),
                quantity,
                api.tokenFor("Client")
        );

        response.then().statusCode(201);

        purchaseId =
                response.jsonPath().getLong("data.id");

        purchasedQuantity = quantity;

        purchaseTimestamp =
                response.jsonPath()
                        .getString("data.purchaseDate");

        assertTrue(purchaseId > 0);
    }

    // -------------------------------
    // My Purchases table verification
    // -------------------------------

    @Then("the My Purchases table should be displayed")
    public void verifyPurchasesTable() {

        assertTrue(
                page().purchasesTableDisplayed()
        );

        page().waitForHistoryLoaded();
    }

    @Then("the My Purchases table should contain the required columns")
    public void verifyRequiredColumns() {

        List<String> expectedColumns = List.of(
                "Plant",
                "Quantity",
                "Unit Price",
                "Total Price",
                "Purchase Date"
        );

        assertEquals(
                "Incorrect purchase table columns",
                expectedColumns,
                page().purchaseColumnNames()
        );
    }

    @Then("the test purchase row should display the correct plant name")
    public void verifyPurchasedPlantName() {

        assertEquals(
                fixture.name(),
                page().purchasedPlantName(purchaseId)
        );
    }

    @Then("the test purchase row should display quantity {int}")
    public void verifyPurchasedQuantity(int quantity) {

        assertEquals(
                quantity,
                page().purchasedQuantity(purchaseId)
        );
    }

    @Then("the test purchase row should display the correct unit price")
    public void verifyPurchasedUnitPrice() {

        assertMoneyEquals(
                "Incorrect purchased unit price",
                unitPrice,
                page().purchasedUnitPrice(purchaseId)
        );
    }

    @Then("the test purchase row should display the correct total price")
    public void verifyPurchasedTotalPrice() {

        BigDecimal expectedTotal =
                unitPrice.multiply(
                        BigDecimal.valueOf(purchasedQuantity)
                );

        assertMoneyEquals(
                "Incorrect purchased total price",
                expectedTotal,
                page().purchasedTotalPrice(purchaseId)
        );
    }

    @Then("the test purchase row should display a purchase date")
    public void verifyPurchaseDateExists() {

        assertFalse(
                "Purchase date is empty",
                page().purchasedDateText(purchaseId)
                        .isBlank()
        );
    }

    @Then("the test purchase plant name should link to its Plant Details page")
    public void verifyPlantDetailsLink() {

        String expectedPath =
                "/client/plants/" + fixture.id();

        assertEquals(
                expectedPath,
                page().purchasedPlantLink(purchaseId)
        );

        page().openPurchasePlantDetails(purchaseId);

        page().waitForPath(expectedPath);

        assertEquals(
                expectedPath,
                page().path()
        );
    }

    // -------------------------------
    // Buy Plant page verification
    // -------------------------------

    @When("the client opens the test Buy Plant page")
    public void openTestBuyPlant() {

        page().openBuyPlant(fixture.id());
    }

    @Then("the purchase UI page title should be {string}")
    public void verifyPageTitle(String expectedTitle) {

        assertEquals(
                expectedTitle,
                page().title()
        );
    }

    @Then("the Buy Plant page should display the correct plant name")
    public void verifyBuyPlantName() {

        assertEquals(
                fixture.name(),
                page().name()
        );
    }

    @Then("the Buy Plant page should display the correct unit price")
    public void verifyBuyPlantUnitPrice() {

        assertMoneyEquals(
                "Incorrect Buy Plant unit price",
                unitPrice,
                page().unitPriceValue()
        );
    }

    @Then("the Buy Plant page should display available stock {int}")
    public void verifyAvailableStock(int stock) {

        String actualStock =
                page().availableStock()
                        .replace(",", "")
                        .trim();

        assertEquals(
                String.valueOf(stock),
                actualStock
        );
    }

    @Then("the Buy Plant quantity input should be displayed")
    public void verifyQuantityInput() {

        assertTrue(
                page().quantityInputDisplayed()
        );
    }

    @Then("the Buy Plant quantity should default to {int}")
    public void verifyDefaultQuantity(int quantity) {

        assertEquals(
                String.valueOf(quantity),
                page().quantityValue()
        );
    }

    @Then("the Buy Plant total should equal the unit price")
    public void verifyDefaultTotal() {

        assertMoneyEquals(
                "Incorrect default total",
                unitPrice,
                page().totalPriceValue()
        );
    }

    @Then("the Confirm Purchase button should be displayed and enabled")
    public void verifyConfirmButton() {

        assertTrue(
                page().confirmButtonDisplayed()
        );

        assertTrue(
                page().canConfirm()
        );
    }

    @Then("the Cancel Purchase button should be displayed")
    public void verifyCancelButton() {

        assertTrue(
                page().cancelButtonDisplayed()
        );
    }

    // -------------------------------
    // Total price calculation
    // -------------------------------

    @When("the client enters purchase quantity {int}")
    public void enterPurchaseQuantity(int quantity) {

        page().enterQuantity(quantity);
    }

    @Then("the displayed purchase total should equal the unit price multiplied by {int}")
    public void verifyCalculatedTotal(int quantity) {

        BigDecimal expectedTotal =
                unitPrice.multiply(
                        BigDecimal.valueOf(quantity)
                );

        assertMoneyEquals(
                "Incorrect total for quantity " + quantity,
                expectedTotal,
                page().totalPriceValue()
        );
    }

    // -------------------------------
    // Successful UI purchase
    // -------------------------------

    @When("the client confirms a purchase of {int} unit(s)")
    public void confirmPurchase(int quantity)
            throws SQLException {

        int clientId =
                ClientDatabaseUtils.getClientId(CLIENT_USER);

        previousPurchaseIds =
                ClientDatabaseUtils
                        .getPurchaseIdsForClient(clientId);

        purchasedQuantity = quantity;

        page().confirm(quantity);
    }

    @Then("the purchase UI client should be redirected to My Purchases")
    public void verifyPurchaseRedirect() {

        page().waitForPath("/client/purchases");

        assertEquals(
                "/client/purchases",
                page().path()
        );
    }

    @Then("the purchase UI success message should be {string}")
    public void verifySuccessMessage(String message) {

        assertEquals(
                message,
                page().alertMessage()
        );
    }

    @Then("the completed UI purchase should appear in My Purchases")
    public void verifyCompletedPurchase()
            throws SQLException {

        int clientId =
                ClientDatabaseUtils.getClientId(CLIENT_USER);

        Set<Long> newPurchaseIds = new HashSet<>(
                ClientDatabaseUtils
                        .getPurchaseIdsForClient(clientId)
        );

        newPurchaseIds.removeAll(previousPurchaseIds);

        assertEquals(
                "Exactly one new purchase should be created",
                1,
                newPurchaseIds.size()
        );

        purchaseId =
                newPurchaseIds.iterator().next();

        assertEquals(
                fixture.name(),
                page().purchasedPlantName(purchaseId)
        );

        assertEquals(
                "/client/plants/" + fixture.id(),
                page().purchasedPlantLink(purchaseId)
        );

        assertEquals(
                1,
                ClientDatabaseUtils.countPurchasesForPlant(
                        fixture.id()
                )
        );
    }

    // -------------------------------
    // Invalid plant ID
    // -------------------------------

    @When("the client opens the Buy Plant page for a nonexistent plant")
    public void openInvalidPlant()
            throws SQLException {

        int invalidPlantId = Integer.MAX_VALUE;

        String sql =
                "SELECT COUNT(*) FROM plants WHERE id = ?";

        try (var connection =
                     ClientDatabaseUtils.getConnection();

             var statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, invalidPlantId);

            try (var result = statement.executeQuery()) {

                assertTrue(result.next());

                assertEquals(
                        "Test plant ID must not exist",
                        0,
                        result.getInt(1)
                );
            }
        }

        page().openBuyPlant(invalidPlantId);
    }

    @Then("the Buy Plant page should display a plant not found message")
    public void verifyPlantNotFound() {

        String message =
                page().plantNotFoundMessage();

        assertTrue(
                "Unexpected error message: " + message,
                message.toLowerCase(Locale.ROOT)
                        .contains("plant not found")
        );
    }

    // -------------------------------
    // Empty purchase history
    // -------------------------------

    @Given("a newly registered client exists with no purchases")
    public void createNewClient()
            throws SQLException {

        String suffix = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);

        newUsername = "qa_pur_" + suffix;

        Map<String, Object> registrationData =
                Map.of(
                        "fullName", "QA Purchase Client",
                        "username", newUsername,
                        "email", newUsername + "@example.com",
                        "password", newPassword,
                        "confirmPassword", newPassword
                );

        Response response =
                authApi.register(registrationData);

        response.then().statusCode(201);

        int clientId =
                ClientDatabaseUtils.getClientId(newUsername);

        assertTrue(
                "New client should not have purchases",
                ClientDatabaseUtils
                        .getPurchaseIdsForClient(clientId)
                        .isEmpty()
        );
    }

    @Given("the new purchase UI client is logged in")
    public void loginNewClient() {

        page().open("/client/login");

        page().signInAs(
                newUsername,
                newPassword
        );

        String authenticatedUser;

        try {

            authenticatedUser = page().signedInUser();

        } catch (org.openqa.selenium.TimeoutException e) {

            throw new AssertionError(
                    "Test precondition failed: newly registered "
                            + "client could not log in. "
                            + "Empty purchase history verification "
                            + "was not executed.",
                    e
            );
        }

        assertEquals(
                "Incorrect authenticated client",
                newUsername,
                authenticatedUser
        );
    }

    @Then("the empty purchase history message should be {string}")
    public void verifyEmptyHistory(String expectedMessage) {

        page().waitForHistoryLoaded();

        assertEquals(
                "A client with no purchases must not see purchase rows",
                0,
                page().displayedPurchaseCount()
        );

        assertEquals(
                expectedMessage,
                page().emptyHistoryMessage()
        );
    }

    @Then("no purchase rows should be displayed")
    public void verifyNoPurchaseRows() {

        assertEquals(
                0,
                page().displayedPurchaseCount()
        );
    }

    @Then("the Browse Plants button should be displayed")
    public void verifyBrowsePlantsButton() {

        assertTrue(
                page().browsePlantsDisplayed()
        );
    }

    // -------------------------------
    // Sri Lankan date and time
    // -------------------------------

    @Then("the test purchase date should be displayed in Sri Lankan local time")
    public void verifySriLankanTime() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "dd MMM yyyy, HH:mm",
                        Locale.ENGLISH
                ).withZone(
                        ZoneId.of("Asia/Colombo")
                );

        String expectedDate =
                formatter.format(
                        Instant.parse(purchaseTimestamp)
                );

        String actualDate =
                page().purchasedDateText(purchaseId);

        assertEquals(
                "Purchase timestamp is not displayed "
                        + "in Sri Lankan local time",
                expectedDate,
                actualDate
        );
    }

    @Then("the test purchase date should follow the required display format")
    public void verifyDateFormat() {

        String actualDate =
                page().purchasedDateText(purchaseId);

        assertTrue(
                "Incorrect purchase date format: " + actualDate,
                actualDate.matches(
                        "\\d{2} [A-Za-z]{3} \\d{4}, \\d{2}:\\d{2}"
                )
        );
    }

    // -------------------------------
    // Utility
    // -------------------------------

    private void assertMoneyEquals(
            String message,
            BigDecimal expected,
            BigDecimal actual) {

        assertEquals(
                message + " | Expected: " + expected
                        + " | Actual: " + actual,
                0,
                expected.compareTo(actual)
        );
    }

    // -------------------------------
    // Test data cleanup
    // -------------------------------

    @After(
            value = "@224157N and @clientPurchases and @ui and @writes",
            order = 100
    )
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
