package pages.clients;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import pages.plants.PlantClientPage;

public class ClientRegistrationPage extends PlantClientPage {

    private static final String REGISTER_PATH =
            "/client/register";

    private static final By TITLE =
            By.cssSelector("[data-testid='register-title']");

    private static final By FORM =
            By.id("register-form");

    private static final By FULL_NAME =
            By.id("fullName");

    private static final By EMAIL =
            By.id("email");

    private static final By USERNAME =
            By.id("username");

    private static final By PASSWORD =
            By.id("password");

    private static final By CONFIRM_PASSWORD =
            By.id("confirmPassword");

    private static final By REGISTER_BUTTON =
            By.id("register-submit");

    private static final By PAGE_ALERT =
            By.id("page-alert");

    private static final By LOGIN_LINK =
            By.id("login-link");

    public ClientRegistrationPage(WebDriver driver) {
        super(driver);
    }

    public void openRegistration() {
        open(REGISTER_PATH);
    }

    public void waitForRegistrationForm() {
        visible(FORM);
    }

    public String registrationTitle() {
        return visible(TITLE).getText();
    }

    public boolean isFormDisplayed() {
        return visible(FORM).isDisplayed();
    }

    public boolean areRegistrationFieldsDisplayed() {

        return visible(FULL_NAME).isDisplayed()
                && visible(EMAIL).isDisplayed()
                && visible(USERNAME).isDisplayed()
                && visible(PASSWORD).isDisplayed()
                && visible(CONFIRM_PASSWORD).isDisplayed();
    }

    public boolean isRegisterButtonDisplayed() {
        return visible(REGISTER_BUTTON).isDisplayed();
    }

    public boolean isLoginLinkDisplayed() {
        return visible(LOGIN_LINK).isDisplayed();
    }

    private void enterText(By locator, String value) {

        WebElement element = visible(locator);

        element.clear();

        if (value != null && !value.isEmpty()) {
            element.sendKeys(value);
        }
    }

    public void enterFullName(String fullName) {
        enterText(FULL_NAME, fullName);
    }

    public void enterEmail(String email) {
        enterText(EMAIL, email);
    }

    public void enterUsername(String username) {
        enterText(USERNAME, username);
    }

    public void enterPassword(String password) {
        enterText(PASSWORD, password);
    }

    public void enterConfirmPassword(String confirmPassword) {
        enterText(CONFIRM_PASSWORD, confirmPassword);
    }

    public void fillRegistrationForm(
            String fullName,
            String email,
            String username,
            String password,
            String confirmPassword) {

        enterFullName(fullName);
        enterEmail(email);
        enterUsername(username);
        enterPassword(password);
        enterConfirmPassword(confirmPassword);
    }

    public void clickRegister() {

        wait.until(
                        ExpectedConditions.elementToBeClickable(
                                REGISTER_BUTTON))
                .click();
    }

    public String fieldError(String field) {

        By errorLocator = By.id(field + "-error");

        return wait.until(webDriver -> {

            WebElement error =
                    webDriver.findElement(errorLocator);

            String message = error.getText().trim();

            return error.isDisplayed() && !message.isEmpty()
                    ? message
                    : null;
        });
    }

    public String pageAlert() {

        return wait.until(webDriver -> {

            String message = webDriver
                    .findElement(PAGE_ALERT)
                    .getText()
                    .trim();

            return message.isEmpty() ? null : message;
        });
    }

    public void waitForRedirect(String expectedPath) {

        wait.until(webDriver ->
                expectedPath.equals(path()));
    }

    public void clickLoginLink() {

        wait.until(
                        ExpectedConditions.elementToBeClickable(
                                LOGIN_LINK))
                .click();
    }
}