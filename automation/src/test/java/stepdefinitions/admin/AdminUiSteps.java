package stepdefinitions.admin;

import hooks.admin.AdminUiBrowser;
import pages.admin.AdminUiPage;
import pages.users.AdminUserManagementPage;
import utils.admin.AdminUiTestData;

import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

import org.openqa.selenium.TimeoutException;

public class AdminUiSteps {

    private final AdminUiTestData testData =
            new AdminUiTestData();

    private AdminUiPage page;

    private Scenario scenario;

    private Map<String, String> beforeCancel;
    private String cancelUsername;

    private long mainCategories;
    private long subCategories;

    private long totalPlants;
    private long lowStock;

    private long salesCount;
    private BigDecimal revenue;

    // =====================================================
    // SCREENSHOT EVIDENCE
    // =====================================================

    @Before("@224140G and @ui and @batch224140G")
    public void evidenceContext(Scenario scenario) {

        this.scenario = scenario;
    }

    private void captureEvidence(String label) {

        if (scenario != null
                && AdminUiBrowser.driver() != null) {

            byte[] screenshot =
                    ((TakesScreenshot) AdminUiBrowser.driver())
                            .getScreenshotAs(OutputType.BYTES);

            scenario.attach(
                    screenshot,
                    "image/png",
                    label
            );
        }
    }

    // =====================================================
    // ADMIN AUTHENTICATION
    // =====================================================

    @Given("the 224140G admin is signed in")
    public void login() {

        assertNotNull(
                "Chrome browser was not initialized",
                AdminUiBrowser.driver()
        );

        AdminUserManagementPage loginPage =
                new AdminUserManagementPage(
                        AdminUiBrowser.driver()
                );

        loginPage.loginAsAdmin();

        page = new AdminUiPage(
                AdminUiBrowser.driver()
        );

        System.out.println(
                "Admin login successful"
        );
    }

    // =====================================================
    // PREPARE TEST DATA
    // =====================================================

    @Given("the 224140G fixture {string} is prepared")
    public void prepare(String testId) throws Exception {

        assertNotNull(
                AdminUiBrowser.driver()
        );

        // Existing User Management Background
        // already performs the Admin login.

        if (page == null) {

            page = new AdminUiPage(
                    AdminUiBrowser.driver()
            );
        }

        testData.prepare(testId);
    }

    // =====================================================
    // OPEN USER MANAGEMENT PAGE
    // =====================================================

    @When("the 224140G admin opens Users")
    public void openUsers() {

        page.openUsers();

        assertEquals(
                "/admin/users",
                page.path()
        );

        assertEquals(
                "ALL",
                page.statusFilter()
        );

        assertEquals(
                "",
                page.searchValue()
        );

        System.out.println(
                "User Management page opened successfully"
        );
    }

    // =====================================================
    // UM-UI-003 TO UM-UI-005 - USER SEARCH
    // =====================================================

    @When("the 224140G admin searches for {string}")
    public void search(String value) {

        page.search(value);

        assertEquals(
                value,
                page.searchValue()
        );

        System.out.println(
                "Search keyword: " + value
        );
    }

    @When("the 224140G admin clears the search")
    public void clearSearch() {

        page.search("");

        assertEquals(
                "",
                page.searchValue()
        );
    }

    @Then("the 224140G displayed usernames are {string}")
    public void verifyDisplayedUsers(String csv) {

        List<String> expected =
                Arrays.asList(csv.split(","));

        List<String> actual =
                page.usernames();

        System.out.println(
                "Expected users: " + expected
        );

        System.out.println(
                "Actual users: " + actual
        );

        assertEquals(
                "Incorrect number of displayed users",
                expected.size(),
                actual.size()
        );

        assertEquals(
                "Incorrect matching usernames",
                new HashSet<>(expected),
                new HashSet<>(actual)
        );

        captureEvidence(
                "Verified user results: " + csv
        );
    }

    @Then("the 224140G displayed email of {string} is {string}")
    public void verifyEmail(
            String username, String expectedEmail) {

        assertEquals(
                expectedEmail,
                page.email(username)
        );
    }

    @Then("the 224140G user list is empty with message {string}")
    public void verifyEmptyResults(String message) {

        assertTrue(
                "User list must be empty",
                page.usernames().isEmpty()
        );

        assertEquals(
                message,
                page.emptyMessage()
        );

        captureEvidence(
                "No matching Client accounts"
        );
    }

    // =====================================================
    // UM-UI-006 AND UM-UI-007 - STATUS FILTERS
    // =====================================================

    @When("the 224140G admin filters status {string}")
    public void filterStatus(String filter) {

        assertEquals(
                "",
                page.searchValue()
        );

        page.filter(filter);

        assertEquals(
                filter,
                page.statusFilter()
        );

        System.out.println(
                "Selected status filter: " + filter
        );
    }

    @Then("the 224140G account {string} is {string} with badge {string} and action {string}")
    public void verifyAccountStatus(
            String username,
            String status,
            String badge,
            String action) {

        try {

            page.waitStatus(username, status);

        } catch (TimeoutException exception) {

            String actualStatus = page.status(username);

            System.out.println("Expected status: " + status);
            System.out.println("Actual status: " + actualStatus);

            assertEquals(
                    "Incorrect account status for " + username,
                    status,
                    actualStatus
            );

            throw exception;
        }

        assertEquals(
                "Incorrect account status",
                status,
                page.status(username)
        );

        assertTrue(
                "Incorrect status badge colour",
                page.badge(username, badge)
        );

        assertTrue(
                "Expected action button is missing",
                page.action(username, action)
        );

        String oppositeAction =
                action.equals("activate")
                        ? "deactivate"
                        : "activate";

        assertFalse(
                "Opposite action must not be displayed",
                page.action(username, oppositeAction)
        );

        System.out.println(
                "Account status verified: "
                        + username + " - " + status
        );

        captureEvidence(
                username + " - " + status
        );
    }

    // =====================================================
    // UM-UI-008 - USERNAME SORTING
    // =====================================================

    @When("the 224140G admin sorts username {string}")
    public void sortUsername(String direction) {

        page.sortUsername(direction);

        assertEquals(
                direction,
                page.sortDirection("username")
        );
    }

    @Then("the 224140G username order is {string}")
    public void verifyUsernameOrder(String csv) {

        List<String> expected =
                Arrays.asList(csv.split(","));

        List<String> actual =
                page.usernames();

        System.out.println(
                "Expected username order: " + expected
        );

        System.out.println(
                "Actual username order: " + actual
        );

        assertEquals(
                "Incorrect username sort order",
                expected,
                actual
        );

        captureEvidence(
                "Verified username sort order"
        );
    }

    // =====================================================
    // UM-UI-009 - DEFAULT REGISTERED DATE SORT
    // =====================================================

    @Then("the 224140G registered date default order is correct")
    public void verifyRegisteredDateOrder() {

        assertEquals(
                "descending",
                page.sortDirection("registeredDate")
        );

        assertEquals(
                "none",
                page.sortDirection("username")
        );

        assertEquals(
                List.of("bobby", "charlie", "alice"),
                page.usernames()
        );

        assertEquals(
                List.of(
                        "22 Nov 2026",
                        "21 Nov 2026",
                        "20 Nov 2026"
                ),
                page.registeredDates()
        );

        System.out.println(
                "Default registration date order verified"
        );

        captureEvidence(
                "Registered date descending order"
        );
    }

    // =====================================================
    // UM-UI-010 AND UM-UI-011 - DEACTIVATION
    // =====================================================

    @When("the 224140G admin requests deactivation of {string}")
    public void requestDeactivate(String username) {

        beforeCancel = page.userDetails(username);

        cancelUsername = username;

        page.requestDeactivate(username);
    }

    @Then("the 224140G confirmation message is {string}")
    public void verifyConfirmation(String expected) {

        assertEquals(
                expected,
                page.confirmation()
        );

        captureEvidence(
                "Deactivation confirmation dialog"
        );
    }

    @When("the 224140G admin confirms deactivation")
    public void confirmDeactivation() {

        page.confirmDeactivate();
    }

    @When("the 224140G admin cancels deactivation")
    public void cancelDeactivation() {

        page.cancelDeactivate();
    }

    @Then("the 224140G cancelled account details remain unchanged")
    public void verifyCancelledAccountDetails() {

        assertFalse(
                "Success message must not appear after cancellation",
                page.successVisible()
        );

        assertFalse(
                "Confirmation dialog must be closed",
                page.confirmationVisible()
        );

        assertEquals(
                "Account details changed after cancellation",
                beforeCancel,
                page.userDetails(cancelUsername)
        );

        System.out.println(
                "Cancellation verified successfully"
        );
    }

    // =====================================================
    // UM-UI-012 - CLIENT ACTIVATION
    // =====================================================

    @When("the 224140G admin activates {string}")
    public void activateClient(String username) {

        page.requestActivate(username);

        assertFalse(
                "Activation must not require confirmation",
                page.confirmationVisible()
        );
    }

    @Then("the 224140G success message is {string}")
    public void verifySuccessMessage(String expected) {

        assertEquals(
                expected,
                page.successMessage()
        );

        System.out.println(
                "Success message verified: " + expected
        );
    }

    @Then("the 224140G confirmation dialog is not displayed")
    public void verifyNoConfirmation() {

        assertFalse(
                page.confirmationVisible()
        );
    }

    // =====================================================
    // AD-UI-013 - CATEGORY SUMMARY
    // =====================================================

    @When("the 224140G admin checks the Category Management records")
    public void verifyCategoryRecords() {

        Map<String, String> actual =
                page.categories();

        Map<String, String> expected = Map.of(
                "Indoor", "—",
                "Outdoor", "—",
                "Succulents", "Indoor",
                "Ferns", "Indoor",
                "Flowers", "Outdoor"
        );

        assertEquals(
                expected,
                actual
        );

        mainCategories = actual.values()
                .stream()
                .filter("—"::equals)
                .count();

        subCategories =
                actual.size() - mainCategories;

        assertEquals(2L, mainCategories);
        assertEquals(3L, subCategories);

        captureEvidence(
                "Category Management records"
        );
    }

    // =====================================================
    // AD-UI-014 - PLANT SUMMARY
    // =====================================================

    @When("the 224140G admin checks the Plant Management records")
    public void verifyPlantRecords() {

        Map<String, Integer> actual =
                page.plantQuantities();

        Map<String, Integer> expected = Map.of(
                "Aloe Vera", 0,
                "Rose", 1,
                "Fern", 4,
                "Cactus", 5,
                "Orchid", 6
        );

        assertEquals(
                expected,
                actual
        );

        totalPlants = actual.size();

        lowStock = actual.values()
                .stream()
                .filter(quantity -> quantity < 5)
                .count();

        assertEquals(5L, totalPlants);
        assertEquals(3L, lowStock);

        captureEvidence(
                "Plant Management records"
        );
    }

    // =====================================================
    // AD-UI-015 - SALES SUMMARY
    // =====================================================

    @When("the 224140G admin checks the Sales Management records")
    public void verifySalesRecords() {

        List<AdminUiPage.SaleRow> records =
                page.sales();

        salesCount = records.size();

        assertEquals(3L, salesCount);

        Set<AdminUiPage.SaleRow> expected = Set.of(

                new AdminUiPage.SaleRow(
                        "Admin", "ADMIN",
                        new BigDecimal("500.00")
                ),

                new AdminUiPage.SaleRow(
                        "user", "CLIENT",
                        new BigDecimal("750.50")
                ),

                new AdminUiPage.SaleRow(
                        "Admin", "ADMIN",
                        new BigDecimal("250.00")
                )
        );

        assertEquals(
                expected,
                new HashSet<>(records)
        );

        revenue = records.stream()
                .map(AdminUiPage.SaleRow::total)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );

        assertEquals(
                new BigDecimal("1500.50"),
                revenue
        );

        captureEvidence(
                "Sales Management records"
        );
    }

    // =====================================================
    // OPEN ADMIN DASHBOARD
    // =====================================================

    @When("the 224140G admin opens Dashboard")
    public void openDashboard() {

        page.openDashboard();

        assertEquals(
                "/admin/dashboard",
                page.path()
        );
    }

    private void verifyDashboardCount(
            String metric, long expected) {

        long actual = Long.parseLong(
                page.dashboardValue(metric)
                        .replace(",", "")
        );

        System.out.println(
                metric + ": Expected = "
                        + expected + ", Actual = " + actual
        );

        assertEquals(
                "Incorrect Dashboard " + metric,
                expected,
                actual
        );
    }

    @Then("the 224140G category summary matches the category records")
    public void verifyCategorySummary() {

        verifyDashboardCount(
                "main-categories",
                mainCategories
        );

        verifyDashboardCount(
                "sub-categories",
                subCategories
        );
    }

    @Then("the 224140G plant summary matches the plant records")
    public void verifyPlantSummary() {

        verifyDashboardCount(
                "total-plants",
                totalPlants
        );

        verifyDashboardCount(
                "low-stock",
                lowStock
        );
    }

    @Then("the 224140G sales summary matches the sales records")
    public void verifySalesSummary() {

        verifyDashboardCount(
                "total-sales",
                salesCount
        );

        String actual =
                page.dashboardValue("total-revenue");

        assertTrue(
                "Revenue must display two decimal places",
                actual.matches("[0-9,]+\\.[0-9]{2}")
        );

        assertEquals(
                revenue,
                new BigDecimal(
                        actual.replace(",", "")
                )
        );
    }

    // =====================================================
    // AD-UI-016 - VIEW USERS NAVIGATION
    // =====================================================

    @When("the 224140G admin selects View users")
    public void selectViewUsers() {

        assertEquals(
                "Client Users",
                page.dashboardCardTitle()
        );

        page.viewUsers();
    }

    @Then("the 224140G User Management destination is correct")
    public void verifyUserManagementDestination() {

        System.out.println(
                "Expected URL: /admin/users"
        );

        System.out.println(
                "Actual URL: " + page.path()
        );

        assertEquals(
                "View Users must navigate to User Management",
                "/admin/users",
                page.path()
        );

        assertEquals(
                "Users",
                page.pageTitle()
        );
    }

    // =====================================================
    // AUTOMATIC TEST DATA CLEANUP
    // =====================================================

    @After(
            value = "@224140G and @ui and @batch224140G",
            order = 1
    )
    public void cleanup() throws Exception {

        testData.cleanup();
    }
}