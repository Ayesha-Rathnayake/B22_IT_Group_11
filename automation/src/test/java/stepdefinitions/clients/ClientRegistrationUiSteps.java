package stepdefinitions.clients;

import api.clients.ClientAuthApiClient;
import hooks.plants.PlantBrowser;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import pages.clients.ClientRegistrationPage;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Locale;

import static org.junit.Assert.*;
import static utils.plants.PlantStoreConfig.CLIENT_USER;

public class ClientRegistrationUiSteps {

    private final ClientAuthApiClient authApiClient =
            new ClientAuthApiClient();

    private Map<String, Object> registrationDetails;

    private String existingEmail;

    private ClientRegistrationPage page() {
        return new ClientRegistrationPage(
                PlantBrowser.driver());
    }

    private WebDriver driver() {
        return PlantBrowser.driver();
    }

    private WebDriverWait waitFor() {
        return new WebDriverWait(
                driver(), Duration.ofSeconds(10));
    }

    private String uniqueValue() {
        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);
    }

    private Map<String, Object> validDetails() {

        String unique = uniqueValue();

        Map<String, Object> details = new HashMap<>();

        details.put("fullName", "Nimal Silva");
        details.put("username", "qa_ui_" + unique);
        details.put("email", "qa_ui_" + unique + "@example.com");
        details.put("password", "Secret@123");
        details.put("confirmPassword", "Secret@123");

        return details;
    }

    private String field(String name) {
        return String.valueOf(registrationDetails.get(name));
    }

    // REG-UI-001: Registration form

    @Given("a guest opens the client registration page")
    public void guestOpensRegistrationPage() {

        page().openRegistration();
        page().waitForRegistrationForm();
    }

    @Then("the client registration form should be displayed")
    public void verifyRegistrationForm() {

        assertTrue(page().isFormDisplayed());

        assertEquals(
                "Create an account",
                page().registrationTitle());

        assertTrue(page().isRegisterButtonDisplayed());
        assertTrue(page().isLoginLinkDisplayed());
    }

    @Then("all five client registration fields should be displayed")
    public void verifyRegistrationFields() {

        assertTrue(page().areRegistrationFieldsDisplayed());
    }

    // Prepare registration test data

    @Given("valid unique client registration details are prepared")
    public void prepareRegistrationDetails() {

        registrationDetails = validDetails();
    }

    @Given("the client registration UI field {string} is {string}")
    public void changeRegistrationField(
            String fieldName, String value) {

        registrationDetails.put(fieldName, value);
    }

    // Submit registration form

    @When("the guest fills and submits the client registration form")
    public void submitRegistrationForm() {

        assertFalse(
                "Test username already exists before registration",
                authApiClient.usernameExists(field("username")));

        page().fillRegistrationForm(
                field("fullName"),
                field("email"),
                field("username"),
                field("password"),
                field("confirmPassword")
        );

        page().clickRegister();
    }

    // REG-UI-002: Successful registration

    @Then("the client should be redirected to {string}")
    public void verifyRedirect(String expectedPath) {

        page().waitForRedirect(expectedPath);

        assertEquals(expectedPath, page().path());
    }

    @Then("the registration success message should be {string}")
    public void verifyRegistrationSuccessMessage(
            String expectedMessage) {

        assertEquals(
                expectedMessage,
                page().pageAlert());
    }

    @Then("the newly registered client should not be automatically logged in")
    public void verifyClientNotAutomaticallyLoggedIn() {

        waitFor().until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("login-form")));

        waitFor().until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(
                                "[data-testid='header-login']")));

        assertTrue(
                "Authenticated username should not be displayed",
                driver().findElements(
                                By.cssSelector(
                                        "[data-testid='header-username']"))
                        .isEmpty());

        assertEquals("/client/login", page().path());
    }

    // REG-UI-003 to REG-UI-007: Validation

    @Then("the client registration UI error for {string} should be {string}")
    public void verifyRegistrationError(
            String fieldName, String expectedMessage) {

        assertEquals(
                expectedMessage,
                page().fieldError(fieldName));
    }

    @Then("the client should remain on the registration page")
    public void verifyRemainsOnRegistrationPage() {

        assertEquals("/client/register", page().path());

        assertTrue(page().isFormDisplayed());
    }

    @Then("no new client account should be created")
    public void verifyNoNewAccountCreated() {

        assertFalse(
                "An account was created despite invalid registration",
                authApiClient.usernameExists(field("username")));
    }

    // REG-UI-007: Duplicate email

    @Given("an existing client account with a lowercase email is prepared")
    public void prepareExistingClient() {

        Map<String, Object> existingDetails = validDetails();

        existingEmail = existingDetails.get("email")
                .toString()
                .toLowerCase(Locale.ROOT);

        existingDetails.put("email", existingEmail);

        Response response =
                authApiClient.register(existingDetails);

        response.then().statusCode(201);

        assertTrue(
                response.jsonPath().getBoolean("success"));

        assertEquals(
                "CLIENT",
                response.jsonPath().getString("data.role"));
    }

    @Given("the client registration email is changed to the existing email in uppercase")
    public void useExistingEmailInUppercase() {

        registrationDetails.put(
                "email",
                existingEmail.toUpperCase(Locale.ROOT));
    }

    // REG-UI-008: Authenticated client redirect

    @Given("an authenticated client is logged in through the UI")
    public void loginAuthenticatedClient() {

        page().open("/client/login");

        page().signIn();

        page().waitForRedirect("/client/plants");

        assertEquals(
                CLIENT_USER,
                page().signedInUser());
    }

    @When("the authenticated client opens the registration page")
    public void authenticatedClientOpensRegistration() {

        page().openRegistration();
    }

    @Then("the client registration form should not be displayed")
    public void verifyRegistrationFormNotDisplayed() {

        waitFor().until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(
                                "[data-testid='header-username']")));

        assertTrue(
                "Registration form should not exist on Plant Catalog",
                driver().findElements(
                        By.id("register-form")).isEmpty());
    }
}