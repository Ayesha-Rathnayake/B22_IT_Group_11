package stepdefinitions.dashboard;

import api.dashboard.AdminDashboardApiClient;
import api.users.UserManagementApiClient;

import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class AdminDashboardApiSteps {

    private static final int CLIENT_ID = 2;

    private static final String ACTIVE = "ACTIVE";
    private static final String INACTIVE = "INACTIVE";

    private final AdminDashboardApiClient dashboardClient =
            new AdminDashboardApiClient();

    private final UserManagementApiClient userClient =
            new UserManagementApiClient();

    private String token;
    private String expectedClientStatus;
    private Response response;


    // Admin authentication

    @Given("the admin is authenticated for dashboard API")
    public void authenticateAdmin() {

        token = userClient.tokenFor("Admin");

        assertNotNull("Admin token should not be null", token);
        assertFalse("Admin token should not be empty", token.isBlank());
    }


    // Retrieve the current client account status

    private String getClientStatus() {

        Response userList = userClient.listUsers(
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

            if (((Number) user.get("id")).intValue() == CLIENT_ID) {

                return (String) user.get("status");
            }
        }

        throw new AssertionError("Seeded client account not found");
    }


    // Update client status

    private Response updateClientStatus(String status) {

        if (ACTIVE.equals(status)) {

            return userClient.activateUser(CLIENT_ID, token);

        } else if (INACTIVE.equals(status)) {

            return userClient.deactivateUser(CLIENT_ID, token);
        }

        throw new IllegalArgumentException(
                "Unsupported client status: " + status
        );
    }


    // Prepare the required initial client status

    @Given("the dashboard client account has status {string}")
    public void prepareClientStatus(String status) {

        if (!status.equals(getClientStatus())) {

            Response setupResponse = updateClientStatus(status);

            assertEquals(
                    "Failed to prepare client account",
                    200,
                    setupResponse.statusCode()
            );
        }

        assertEquals(status, getClientStatus());

        System.out.println("Initial client status: " + status);
    }


    // Retrieve dashboard summary

    @When("the admin requests the dashboard summary")
    public void retrieveDashboardSummary() {

        response = dashboardClient.getDashboardSummary(token);
    }


    // Verify successful dashboard response

    @Then("the dashboard response should be successful")
    public void verifyDashboardResponse() {

        assertEquals(
                "Incorrect dashboard HTTP status",
                200,
                response.statusCode()
        );

        assertTrue(
                response.jsonPath().getBoolean("success")
        );

        assertEquals(
                "Dashboard summary retrieved successfully",
                response.jsonPath().getString("message")
        );
    }


    // AD-API-012 - Verify category counts

    @Then("the dashboard category counts should be {int} and {int}")
    public void verifyCategoryCounts(int main, int sub) {

        assertEquals(
                "Incorrect main category count",
                main,
                response.jsonPath()
                        .getInt("data.categories.mainCategories")
        );

        assertEquals(
                "Incorrect sub-category count",
                sub,
                response.jsonPath()
                        .getInt("data.categories.subCategories")
        );

        System.out.println("Dashboard category counts verified");
    }


    // AD-API-012 - Verify plant counts

    @Then("the dashboard plant counts should be {int} and {int}")
    public void verifyPlantCounts(int total, int lowStock) {

        assertEquals(
                "Incorrect total plant count",
                total,
                response.jsonPath().getInt("data.plants.total")
        );

        assertEquals(
                "Incorrect low-stock plant count",
                lowStock,
                response.jsonPath().getInt("data.plants.lowStock")
        );

        System.out.println("Dashboard plant counts verified");
    }


    // AD-API-012 - Verify sales count and revenue

    @Then("the dashboard sales count should be {int} with revenue {int}")
    public void verifySalesCounts(int total, int revenue) {

        assertEquals(
                "Incorrect total sales count",
                total,
                response.jsonPath().getInt("data.sales.total")
        );

        Object actualRevenue = response.jsonPath()
                .get("data.sales.revenue");

        assertNotNull("Revenue should not be null", actualRevenue);

        BigDecimal expected = BigDecimal.valueOf(revenue);

        BigDecimal actual =
                new BigDecimal(actualRevenue.toString());

        assertEquals(
                "Incorrect total revenue",
                0,
                expected.compareTo(actual)
        );

        System.out.println("Dashboard sales and revenue verified");
    }


    // AD-API-012, AD-API-014, AD-API-015 - Verify user counts

    @Then("the dashboard user counts should be {int} total {int} active and {int} inactive")
    public void verifyUserCounts(int total, int active, int inactive) {

        assertEquals(
                "Incorrect total user count",
                total,
                response.jsonPath().getInt("data.users.total")
        );

        assertEquals(
                "Incorrect active user count",
                active,
                response.jsonPath().getInt("data.users.active")
        );

        assertEquals(
                "Incorrect inactive user count",
                inactive,
                response.jsonPath().getInt("data.users.inactive")
        );

        assertEquals(
                "Total users must equal active plus inactive users",
                total,
                active + inactive
        );

        System.out.println("Total users: " + total);
        System.out.println("Active users: " + active);
        System.out.println("Inactive users: " + inactive);
    }


    // AD-API-014, AD-API-015 - Change client status

    @When("the admin changes the dashboard client status to {string}")
    public void changeClientStatus(String status) {

        expectedClientStatus = status;

        response = updateClientStatus(status);
    }


    // Verify successful status update

    @Then("the dashboard client status update should be successful")
    public void verifyStatusUpdate() {

        assertEquals(200, response.statusCode());

        assertTrue(
                response.jsonPath().getBoolean("success")
        );

        String expectedMessage = ACTIVE.equals(expectedClientStatus)
                ? "User activated successfully."
                : "User deactivated successfully.";

        assertEquals(
                expectedMessage,
                response.jsonPath().getString("message")
        );

        assertEquals(
                expectedClientStatus,
                response.jsonPath().getString("data.status")
        );

        assertEquals(expectedClientStatus, getClientStatus());

        System.out.println(
                "Updated client status: " + expectedClientStatus
        );
    }


    // Restore seeded client account after dashboard tests

    @After("@224140G and @admin-dashboard and @api")
    public void restoreClientAccount() {

        if (token != null && !ACTIVE.equals(getClientStatus())) {

            Response cleanupResponse =
                    userClient.activateUser(CLIENT_ID, token);

            assertEquals(
                    "Failed to restore client account",
                    200,
                    cleanupResponse.statusCode()
            );

            assertEquals(ACTIVE, getClientStatus());

            System.out.println("Client account restored to ACTIVE");
        }
    }
}