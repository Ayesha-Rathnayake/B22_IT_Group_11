package stepdefinitions.clients;

import api.clients.ClientAuthApiClient;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Locale;

import static org.junit.Assert.*;

public class ClientRegistrationApiSteps {

    private final ClientAuthApiClient api =
            new ClientAuthApiClient();

    private Map<String, Object> requestBody;
    private Response response;
    private String existingUsername;

    private String uniqueValue() {
        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);
    }

    @Given("a valid client registration request")
    public void validRegistrationRequest() {

        String unique = uniqueValue();

        requestBody = new HashMap<>();

        requestBody.put("fullName", "Nimal Silva");
        requestBody.put("username", "qa_" + unique);
        requestBody.put("email",
                "qa_" + unique + "@example.com");
        requestBody.put("password", "Secret@123");
        requestBody.put("confirmPassword", "Secret@123");
    }

    @Given("the registration username has exactly {int} characters")
    public void usernameLength(int length) {

        String username = uniqueValue()
                .substring(0, length);

        requestBody.put("username", username);
    }

    @Given("the registration field {string} is {string}")
    public void changeRegistrationField(
            String field, String value) {

        requestBody.put(field, value);
    }

    @When("the guest submits the registration request")
    public void submitRegistration() {

        response = api.register(requestBody);

        System.out.println(
                "Registration HTTP Status: "
                        + response.statusCode());

        response.prettyPrint();
    }

    @Then("the registration response status should be {int}")
    public void verifyStatus(int expectedStatus) {

        assertNotNull("No API response received", response);

        assertEquals(
                "Unexpected registration HTTP status",
                expectedStatus,
                response.statusCode());
    }

    @Then("the registration response message should be {string}")
    public void verifyMessage(String expectedMessage) {

        String actualMessage =
                response.jsonPath().getString("message");

        assertEquals(
                "Unexpected registration response message",
                expectedMessage,
                actualMessage);
    }

    @Then("the registration error for {string} should be {string}")
    public void verifyFieldError(
            String field, String expectedError) {

        Object actualError =
                response.jsonPath().get("errors." + field);

        assertNotNull(
                "No validation error returned for " + field
                        + ". Response: " + response.asString(),
                actualError);

        if (actualError instanceof java.util.List<?> errors) {

            assertTrue(
                    "Expected error: " + expectedError
                            + ", Actual errors: " + errors,
                    errors.contains(expectedError));

        } else {

            assertEquals(
                    "Incorrect validation message for " + field,
                    expectedError,
                    actualError.toString());
        }
    }

    @Given("an existing registered client with a lowercase username")
    public void createExistingClient() {

        validRegistrationRequest();

        existingUsername = requestBody
                .get("username")
                .toString()
                .toLowerCase(Locale.ROOT);

        requestBody.put("username", existingUsername);

        Response setupResponse = api.register(requestBody);

        assertEquals(
                "Test prerequisite failed: "
                        + setupResponse.asString(),
                201,
                setupResponse.statusCode());
    }

    @Given("a registration request using the existing username in uppercase")
    public void duplicateUppercaseUsername() {

        validRegistrationRequest();

        requestBody.put(
                "username",
                existingUsername.toUpperCase(Locale.ROOT));
    }

    @Then("the registered account should have the CLIENT role")
    public void verifyClientRole() {

        String actualRole = response
                .jsonPath()
                .getString("data.role");

        assertEquals(
                "Registered account must have CLIENT role",
                "CLIENT",
                actualRole);
    }
}