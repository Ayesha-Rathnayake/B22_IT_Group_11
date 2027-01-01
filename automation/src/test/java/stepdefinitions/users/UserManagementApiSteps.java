package stepdefinitions.users;

import api.users.UserManagementApiClient;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

import io.cucumber.java.After;

public class UserManagementApiSteps {

    private final UserManagementApiClient apiClient =
            new UserManagementApiClient();

    private String token;
    private String clientToken;
    private Response response;

    // Admin authentication

    @Given("the admin is authenticated for user management API")
    public void authenticateAdmin() {

        token = apiClient.tokenFor("Admin");

        assertNotNull(
                "Admin token should not be null",
                token
        );

        assertFalse(
                "Admin token should not be empty",
                token.isBlank()
        );
    }

    // UM-API-001 - Retrieve users with default parameters

    @When("the admin requests the user list with default parameters")
    public void retrieveDefaultUserList() {

        response = apiClient.listUsers(
                Map.of(),
                token
        );
    }

    // Verify HTTP response status

    @Then("the user management response status should be {int}")
    public void verifyResponseStatus(int expectedStatus) {

        assertEquals(
                "Incorrect HTTP response status",
                expectedStatus,
                response.statusCode()
        );
    }

    // UM-API-001 - Verify default user list

    @Then("the default client user list should be returned correctly")
    public void verifyDefaultUserList() {

        assertTrue(
                response.jsonPath().getBoolean("success")
        );

        assertEquals(
                "Users retrieved successfully",
                response.jsonPath().getString("message")
        );

        List<String> usernames =
                response.jsonPath()
                        .getList("data.content.username");

        assertEquals(
                "Only the seeded client account should be returned",
                List.of("user"),
                usernames
        );

        assertEquals(
                1,
                response.jsonPath().getInt("data.page")
        );

        assertEquals(
                10,
                response.jsonPath().getInt("data.size")
        );

        assertEquals(
                1,
                response.jsonPath().getInt("data.totalElements")
        );

        assertEquals(
                1,
                response.jsonPath().getInt("data.totalPages")
        );

        assertTrue(
                response.jsonPath().getBoolean("data.first")
        );

        assertTrue(
                response.jsonPath().getBoolean("data.last")
        );

        System.out.println("Default client user list verified");
    }

    // UM-API-002, UM-API-003, UM-API-004 - Search users

    @When("the admin searches the user list using {string}")
    public void searchUsers(String keyword) {

        response = apiClient.listUsers(
                Map.of(
                        "search", keyword,
                        "status", "ALL",
                        "page", 1,
                        "size", 10,
                        "sortBy", "registeredDate",
                        "sortDir", "desc"
                ),
                token
        );

        System.out.println("Search keyword: " + keyword);
    }


    // Verify successful user retrieval

    private void verifySuccessfulUserRetrieval() {

        assertTrue(
                "Response success should be true",
                response.jsonPath().getBoolean("success")
        );

        assertEquals(
                "Users retrieved successfully",
                response.jsonPath().getString("message")
        );
    }


    // UM-API-002 - Verify username search

    @Then("the user search should return username {string}")
    public void verifyUsernameSearch(String expectedUsername) {

        verifySuccessfulUserRetrieval();

        List<String> usernames = response.jsonPath()
                .getList("data.content.username");

        assertEquals(
                "Incorrect username search result",
                List.of(expectedUsername),
                usernames
        );

        assertEquals(
                "Incorrect total number of matching users",
                1,
                response.jsonPath().getInt("data.totalElements")
        );

        System.out.println("Expected username: " + expectedUsername);
        System.out.println("Actual usernames: " + usernames);
    }


    // UM-API-003 - Verify email search

    @Then("the user search should return email {string}")
    public void verifyEmailSearch(String expectedEmail) {

        verifySuccessfulUserRetrieval();

        List<String> emails = response.jsonPath()
                .getList("data.content.email");

        assertEquals(
                "Incorrect email search result",
                List.of(expectedEmail),
                emails
        );

        assertEquals(
                "Incorrect total number of matching users",
                1,
                response.jsonPath().getInt("data.totalElements")
        );

        System.out.println("Expected email: " + expectedEmail);
        System.out.println("Actual emails: " + emails);
    }


    // UM-API-004 - Verify empty search result

    @Then("the user search result should be empty")
    public void verifyEmptySearchResult() {

        verifySuccessfulUserRetrieval();

        List<?> users = response.jsonPath()
                .getList("data.content");

        assertNotNull(
                "User content should not be null",
                users
        );

        assertTrue(
                "No matching users should be returned",
                users.isEmpty()
        );

        assertEquals(
                "Total elements should be zero",
                0,
                response.jsonPath().getInt("data.totalElements")
        );

        assertEquals(
                "Total pages should be zero",
                0,
                response.jsonPath().getInt("data.totalPages")
        );

        System.out.println("Empty search result verified");
    }

    // UM-API-005, UM-API-006 - Filter users by status

    @When("the admin filters the user list by status {string}")
    public void filterUsersByStatus(String status) {

        response = apiClient.listUsers(
                Map.of(
                        "status", status,
                        "page", 1,
                        "size", 10,
                        "sortBy", "registeredDate",
                        "sortDir", "desc"
                ),
                token
        );

        System.out.println("Selected status: " + status);
    }


    // UM-API-005 - Verify active client accounts

    @Then("only the active client account {string} should be returned")
    public void verifyActiveClientAccount(String expectedUsername) {

        verifySuccessfulUserRetrieval();

        List<String> usernames = response.jsonPath()
                .getList("data.content.username");

        List<String> statuses = response.jsonPath()
                .getList("data.content.status");

        assertEquals(
                "Incorrect client account returned",
                List.of(expectedUsername),
                usernames
        );

        assertEquals(
                "Only active accounts should be returned",
                List.of("ACTIVE"),
                statuses
        );

        assertEquals(
                "Incorrect total number of active users",
                1,
                response.jsonPath().getInt("data.totalElements")
        );

        System.out.println("Returned usernames: " + usernames);
        System.out.println("Returned statuses: " + statuses);
        System.out.println("Active status filter verified");
    }

    // UM-API-007, UM-API-008, UM-API-009 - Page size validation

    @When("the admin requests the user list with page size {int}")
    public void retrieveUsersWithPageSize(int pageSize) {

        response = apiClient.listUsers(
                Map.of(
                        "status", "ALL",
                        "page", 1,
                        "size", pageSize,
                        "sortBy", "registeredDate",
                        "sortDir", "desc"
                ),
                token
        );

        System.out.println("Requested page size: " + pageSize);
    }


    // UM-API-007 - Verify minimum valid page size

    @Then("the minimum page size response should be correct")
    public void verifyMinimumPageSize() {

        verifySuccessfulUserRetrieval();

        List<String> usernames = response.jsonPath()
                .getList("data.content.username");

        assertEquals(
                "Only one client account should be returned",
                List.of("user"),
                usernames
        );

        assertEquals(
                "Incorrect page number",
                1,
                response.jsonPath().getInt("data.page")
        );

        assertEquals(
                "Incorrect page size",
                1,
                response.jsonPath().getInt("data.size")
        );

        assertEquals(
                "Incorrect total elements",
                1,
                response.jsonPath().getInt("data.totalElements")
        );

        assertEquals(
                "Incorrect total pages",
                1,
                response.jsonPath().getInt("data.totalPages")
        );

        assertTrue(
                "First page should be true",
                response.jsonPath().getBoolean("data.first")
        );

        assertTrue(
                "Last page should be true",
                response.jsonPath().getBoolean("data.last")
        );

        System.out.println("Minimum page size verified");
    }


    // UM-API-008, UM-API-009 - Verify invalid page size

    @Then("the page size validation error should be {string}")
    public void verifyPageSizeValidationError(String expectedMessage) {

        assertFalse(
                "Response success should be false",
                response.jsonPath().getBoolean("success")
        );

        assertEquals(
                "Incorrect validation error message",
                expectedMessage,
                response.jsonPath().getString("message")
        );

        Object data = response.jsonPath().get("data");

        if (data instanceof Map<?, ?> dataMap) {
            assertNull(
                    "No user list should be returned",
                    dataMap.get("content")
            );
        } else {
            assertNull(
                    "No user data should be returned",
                    data
            );
        }

        System.out.println(
                "Validation error: " +
                        response.jsonPath().getString("message")
        );
    }

    // Retrieve the current status of a client account

    private String getClientStatus(int userId) {

        Response userList = apiClient.listUsers(
                Map.of(
                        "search", "user",
                        "status", "ALL",
                        "page", 1,
                        "size", 10
                ),
                token
        );

        assertEquals(200, userList.statusCode());

        List<Map<String, Object>> users = userList.jsonPath()
                .getList("data.content");

        for (Map<String, Object> user : users) {

            if (((Number) user.get("id")).intValue() == userId) {

                return (String) user.get("status");
            }
        }

        throw new AssertionError(
                "Client account not found: " + userId
        );
    }


    // Prepare the required initial account status

    @Given("client account {int} has status {string}")
    public void prepareClientStatus(int userId, String expectedStatus) {

        String currentStatus = getClientStatus(userId);

        if (!expectedStatus.equals(currentStatus)) {

            Response setupResponse;

            if ("ACTIVE".equals(expectedStatus)) {

                setupResponse = apiClient.activateUser(userId, token);

            } else {

                setupResponse = apiClient.deactivateUser(userId, token);
            }

            assertEquals(
                    "Failed to prepare client account",
                    200,
                    setupResponse.statusCode()
            );
        }

        assertEquals(
                "Incorrect initial client status",
                expectedStatus,
                getClientStatus(userId)
        );

        System.out.println("Initial client status: " + expectedStatus);
    }


    // UM-API-010, UM-API-013 - Deactivate client

    @When("the admin deactivates client account {int}")
    public void deactivateClientAccount(int userId) {

        response = apiClient.deactivateUser(userId, token);

        System.out.println("Deactivation requested for user: " + userId);
    }


    // UM-API-011 - Activate client

    @When("the admin activates client account {int}")
    public void activateClientAccount(int userId) {

        response = apiClient.activateUser(userId, token);

        System.out.println("Activation requested for user: " + userId);
    }


    // Verify successful account status update

    @Then("the user status update should be successful with message {string}")
    public void verifySuccessfulStatusUpdate(String expectedMessage) {

        assertTrue(
                "Response success should be true",
                response.jsonPath().getBoolean("success")
        );

        assertEquals(
                "Incorrect response message",
                expectedMessage,
                response.jsonPath().getString("message")
        );

        System.out.println("Response message: " + expectedMessage);
    }


    // Verify the updated account status

    @Then("client account {int} should have updated status {string}")
    public void verifyUpdatedClientStatus(int userId, String expectedStatus) {

        assertEquals(
                "Incorrect status in update response",
                expectedStatus,
                response.jsonPath().getString("data.status")
        );

        Response verificationResponse = apiClient.listUsers(
                Map.of(
                        "search", "user",
                        "status", expectedStatus,
                        "page", 1,
                        "size", 10,
                        "sortBy", "registeredDate",
                        "sortDir", "desc"
                ),
                token
        );

        assertEquals(200, verificationResponse.statusCode());

        List<Integer> userIds = verificationResponse.jsonPath()
                .getList("data.content.id");

        assertTrue(
                "Updated account should be returned",
                userIds.contains(userId)
        );

        assertEquals(
                "Incorrect updated account status",
                expectedStatus,
                getClientStatus(userId)
        );

        System.out.println("Updated client status: " + expectedStatus);
    }


    // UM-API-013 - Verify error response

    @Then("the user management error message should be {string}")
    public void verifyUserManagementError(String expectedMessage) {

        assertFalse(
                "Response success should be false",
                response.jsonPath().getBoolean("success")
        );

        assertEquals(
                "Incorrect error message",
                expectedMessage,
                response.jsonPath().getString("message")
        );

        System.out.println("Error message: " + expectedMessage);
    }


    // Restore the seeded client account after status-changing tests

    @After("@224140G and (@UM-API-010 or @UM-API-011 or @UM-API-016)")
    public void restoreClientAccount() {

        if (token != null && !"ACTIVE".equals(getClientStatus(2))) {

            Response cleanupResponse = apiClient.activateUser(2, token);

            assertEquals(
                    "Failed to restore client account",
                    200,
                    cleanupResponse.statusCode()
            );

            assertEquals("ACTIVE", getClientStatus(2));

            System.out.println("Client account restored to ACTIVE");
        }
    }

    // UM-API-016 - Obtain active client authentication token

    @Given("the active client obtains an authentication token")
    public void authenticateActiveClient() {

        clientToken = apiClient.tokenFor("Client");

        assertNotNull(
                "Client token should not be null",
                clientToken
        );

        assertFalse(
                "Client token should not be empty",
                clientToken.isBlank()
        );

        assertNotEquals(
                "Client token must be different from Admin token",
                token,
                clientToken
        );

        System.out.println("Active client authenticated successfully");
    }


    // UM-API-016 - Access Admin API using previous Client token

    @When("the inactive client requests the admin user list using the previous token")
    public void requestAdminUsersWithInactiveClientToken() {

        assertEquals(
                "Client account must be inactive",
                "INACTIVE",
                getClientStatus(2)
        );

        response = apiClient.listUsers(
                Map.of(
                        "page", 1,
                        "size", 10
                ),
                clientToken
        );

        System.out.println("Admin API requested using inactive Client token");

        System.out.println(
                "Actual HTTP status: " + response.statusCode()
        );
    }


    // UM-API-016 - Verify unauthorized access is denied

    @Then("the inactive client should be denied access to the admin user list")
    public void verifyInactiveClientAccessDenied() {

        int actualStatus = response.statusCode();

        System.out.println("Expected HTTP status: 401 or 403");
        System.out.println("Actual HTTP status: " + actualStatus);

        assertTrue(
                "BUG-UM-002: Expected HTTP 401 or 403 but received "
                        + actualStatus,
                actualStatus == 401 || actualStatus == 403
        );

        if (!response.asString().isBlank()) {

            Object data = response.jsonPath().get("data");

            if (data instanceof Map<?, ?> dataMap) {

                Object content = dataMap.get("content");

                assertTrue(
                        "User records must not be disclosed",
                        content == null ||
                                (content instanceof List<?> records
                                        && records.isEmpty())
                );

            } else {

                assertNull(
                        "No user data should be disclosed",
                        data
                );
            }
        }

        System.out.println("Unauthorized access denied successfully");
    }
}