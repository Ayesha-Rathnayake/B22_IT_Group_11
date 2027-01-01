package stepdefinitions.users;

import hooks.admin.AdminUiBrowser;
import pages.users.AdminUserManagementPage;
import utils.users.UserPaginationFixture;

import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class UserManagementUiSteps {

    private AdminUserManagementPage userPage;

    private static final int CLIENT_USER_ID = 2;

    private final UserPaginationFixture paginationFixture =
            new UserPaginationFixture();

    private List<String> expectedPaginationUsers;
    private List<String> firstPageUsernames;

    // =====================================================
    // ADMIN UI AUTHENTICATION
    // =====================================================

    @Given("the admin is signed in for user management UI")
    public void adminLogin() {

        assertNotNull(
                "Chrome browser was not initialized",
                AdminUiBrowser.driver()
        );

        userPage = new AdminUserManagementPage(
                AdminUiBrowser.driver()
        );

        userPage.loginAsAdmin();

        System.out.println(
                "Admin logged in successfully"
        );
    }

    @When("the admin opens the User Management page")
    public void openUserManagementPage() {

        userPage.openUsersPage();

        assertEquals(
                "Incorrect page URL",
                "/admin/users",
                userPage.getCurrentPath()
        );

        assertEquals(
                "Incorrect page title",
                "Users",
                userPage.getPageTitle()
        );

        System.out.println(
                "User Management page opened successfully"
        );
    }

    // =====================================================
    // UM-UI-001 - VERIFY ONLY CLIENT ACCOUNTS
    // =====================================================

    @Then("only the Client account {string} should be displayed")
    public void verifyOnlyClientAccounts(
            String expectedUsername) {

        List<String> actualUsernames =
                userPage.getDisplayedUsernames();

        System.out.println(
                "Expected usernames: "
                        + List.of(expectedUsername)
        );

        System.out.println(
                "Actual usernames: " + actualUsernames
        );

        assertEquals(
                "Only the seeded Client account should be displayed",
                List.of(expectedUsername),
                actualUsernames
        );

        assertFalse(
                "Admin account must not be displayed",
                actualUsernames.contains("admin")
        );
    }

    // =====================================================
    // UM-UI-001 - VERIFY TABLE COLUMNS
    // =====================================================

    @Then("all required user table columns should be displayed")
    public void verifyUserTableColumns() {

        List<String> expectedHeaders = List.of(
                "Username",
                "Full Name",
                "Email",
                "Registered Date",
                "Status",
                "Action"
        );

        List<String> actualHeaders =
                userPage.getTableHeaders();

        assertEquals(
                "Incorrect user table columns",
                expectedHeaders,
                actualHeaders
        );

        System.out.println(
                "All required table columns verified"
        );
    }

    // =====================================================
    // UM-UI-001 - VERIFY CLIENT ACCOUNT DETAILS
    // =====================================================

    @Then("the Client account details should be displayed correctly")
    public void verifyClientAccountDetails() {

        assertEquals(
                "Incorrect username",
                "user",
                userPage.getUsername(CLIENT_USER_ID)
        );

        assertEquals(
                "Incorrect full name",
                "Test Client",
                userPage.getFullName(CLIENT_USER_ID)
        );

        assertEquals(
                "Incorrect email",
                "user@qatraining.local",
                userPage.getEmail(CLIENT_USER_ID)
        );

        String registeredDate =
                userPage.getRegisteredDate(CLIENT_USER_ID);

        assertFalse(
                "Registered date should not be empty",
                registeredDate.isBlank()
        );

        assertEquals(
                "Incorrect status",
                "Active",
                userPage.getStatus(CLIENT_USER_ID)
        );

        assertTrue(
                "Deactivate button should be displayed",
                userPage.isDeactivateButtonDisplayed(
                        CLIENT_USER_ID
                )
        );

        System.out.println(
                "Username: "
                        + userPage.getUsername(CLIENT_USER_ID)
        );

        System.out.println(
                "Full Name: "
                        + userPage.getFullName(CLIENT_USER_ID)
        );

        System.out.println(
                "Email: "
                        + userPage.getEmail(CLIENT_USER_ID)
        );

        System.out.println(
                "Registered Date: " + registeredDate
        );

        System.out.println(
                "Status: "
                        + userPage.getStatus(CLIENT_USER_ID)
        );

        System.out.println(
                "All Client account details verified successfully"
        );
    }

    // =====================================================
    // UM-UI-002 - PREPARE TEST DATA
    // =====================================================

    @Given("exactly 11 Client accounts exist for pagination testing")
    public void preparePaginationUsers() throws Exception {

        expectedPaginationUsers =
                paginationFixture.createPaginationUsers();

        assertEquals(
                11,
                expectedPaginationUsers.size()
        );

        System.out.println(
                "11 Client accounts prepared successfully"
        );
    }

    // =====================================================
    // UM-UI-002 - VERIFY FIRST PAGE
    // =====================================================

    @Then("the first page should display 10 Client users")
    public void verifyFirstPage() {

        List<String> actualUsers =
                userPage.getDisplayedUsernames();

        assertEquals(
                1,
                userPage.getCurrentPageNumber()
        );

        assertEquals(
                "First page should display 10 users",
                10,
                actualUsers.size()
        );

        assertEquals(
                "Duplicate users found on first page",
                10,
                new HashSet<>(actualUsers).size()
        );

        if (firstPageUsernames == null) {

            firstPageUsernames = List.copyOf(actualUsers);

        } else {

            assertEquals(
                    "Original first page records were not restored",
                    firstPageUsernames,
                    actualUsers
            );
        }

        System.out.println(
                "Page 1 users: " + actualUsers
        );
    }

    @When("the admin navigates to the next user page")
    public void navigateToNextPage() {

        userPage.goToNextPage();
    }

    // =====================================================
    // UM-UI-002 - VERIFY SECOND PAGE
    // =====================================================

    @Then("the second page should display 1 Client user")
    public void verifySecondPage() {

        List<String> secondPageUsernames =
                userPage.getDisplayedUsernames();

        assertEquals(
                2,
                userPage.getCurrentPageNumber()
        );

        assertEquals(
                "Second page should display one user",
                1,
                secondPageUsernames.size()
        );

        Set<String> allUsers =
                new HashSet<>(firstPageUsernames);

        allUsers.addAll(secondPageUsernames);

        assertEquals(
                "Users duplicated or missing across pages",
                11,
                allUsers.size()
        );

        assertEquals(
                "Incorrect users displayed across pages",
                new HashSet<>(expectedPaginationUsers),
                allUsers
        );

        System.out.println(
                "Page 2 users: " + secondPageUsernames
        );

        System.out.println(
                "Pagination verified successfully"
        );
    }

    @When("the admin navigates to the previous user page")
    public void navigateToPreviousPage() {

        userPage.goToPreviousPage();
    }

    // =====================================================
    // UM-UI-002 - CLEANUP TEST DATA
    // =====================================================

    @After(value = "@224140G and @UM-UI-002", order = 1)
    public void cleanupPaginationUsers() throws Exception {

        paginationFixture.cleanup();
    }
}