package pages.users;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.time.Duration;
import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;
import static utils.plants.PlantStoreConfig.*;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Dimension;

import org.openqa.selenium.Keys;

public class AdminUserManagementPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // =====================================================
    // SELENIUM LOCATORS
    // =====================================================

    private final By usernameInput = By.id("username");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.id("login-submit");
    private final By pageTitle = By.cssSelector("h1");
    private final By usersTable = By.id("users-table");

    private final By userRows =
            By.cssSelector("#users-body tr[data-id]");

    private final By usernameCell =
            By.cssSelector(".user-username");

    private final By fullNameCell =
            By.cssSelector(".user-fullname");

    private final By emailCell =
            By.cssSelector(".user-email");

    private final By registeredDateCell =
            By.cssSelector(".user-registered");

    private final By statusCell =
            By.cssSelector(".user-status");

    private final By deactivateButton =
            By.cssSelector(".btn-deactivate");

    private final By currentPage =
            By.cssSelector(
                    "#pagination button[aria-current='page']"
            );

    private final By nextPageButton =
            By.cssSelector(
                    "#pagination button[aria-label='Next page']"
            );

    private final By previousPageButton =
            By.cssSelector(
                    "#pagination button[aria-label='Previous page']"
            );

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public AdminUserManagementPage(WebDriver driver) {

        this.driver = driver;
        this.wait = new WebDriverWait(
                driver, Duration.ofSeconds(15)
        );
    }

    // =====================================================
    // ADMIN AUTHENTICATION
    // =====================================================

    public void loginAsAdmin() {

        driver.get(BASE_URL + "/admin/login");

        wait.until(
                visibilityOfElementLocated(usernameInput)
        ).sendKeys(ADMIN_USER);

        driver.findElement(passwordInput)
                .sendKeys(ADMIN_PASSWORD);

        wait.until(
                elementToBeClickable(loginButton)
        ).click();

        wait.until(webDriver ->
                getCurrentPath().equals("/admin/dashboard")
        );
    }

    public String getCurrentPath() {

        return URI.create(driver.getCurrentUrl())
                .getPath();
    }

    public void openUsersPage() {

        driver.manage().window().setSize(
                new Dimension(1200, 720)
        );

        driver.get(BASE_URL + "/admin/users");

        wait.until(
                visibilityOfElementLocated(usersTable)
        );
    }

    public String getPageTitle() {

        return wait.until(
                visibilityOfElementLocated(pageTitle)
        ).getText();
    }

    // =====================================================
    // UM-UI-001 - USER TABLE
    // =====================================================

    public List<String> getTableHeaders() {

        return driver.findElements(
                        By.cssSelector("#users-table thead th")
                )
                .stream()
                .map(WebElement::getText)
                .toList();
    }

    public List<String> getDisplayedUsernames() {

        wait.until(
                visibilityOfElementLocated(userRows)
        );

        return driver.findElements(userRows)
                .stream()
                .map(row -> row.findElement(usernameCell)
                        .getText())
                .toList();
    }

    public WebElement getUserRow(int userId) {

        return wait.until(
                visibilityOfElementLocated(
                        By.cssSelector(
                                "#users-body tr[data-id='"
                                        + userId + "']"
                        )
                )
        );
    }

    public String getUsername(int userId) {

        return getUserRow(userId)
                .findElement(usernameCell)
                .getText();
    }

    public String getFullName(int userId) {

        return getUserRow(userId)
                .findElement(fullNameCell)
                .getText();
    }

    public String getEmail(int userId) {

        return getUserRow(userId)
                .findElement(emailCell)
                .getText();
    }

    public String getRegisteredDate(int userId) {

        return getUserRow(userId)
                .findElement(registeredDateCell)
                .getText();
    }

    public String getStatus(int userId) {

        return getUserRow(userId)
                .findElement(statusCell)
                .getText();
    }

    public boolean isDeactivateButtonDisplayed(int userId) {

        return getUserRow(userId)
                .findElements(deactivateButton)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    // =====================================================
    // UM-UI-002 - PAGINATION
    // =====================================================

    public int getCurrentPageNumber() {

        return Integer.parseInt(
                wait.until(
                        visibilityOfElementLocated(currentPage)
                ).getText()
        );
    }

    public void goToNextPage() {

        WebElement previousRow = wait.until(
                visibilityOfElementLocated(userRows)
        );

        WebElement nextButton = wait.until(
                elementToBeClickable(nextPageButton)
        );

        nextButton.sendKeys(Keys.ENTER);

        wait.until(stalenessOf(previousRow));

        wait.until(textToBe(currentPage, "2"));
    }

    public void goToPreviousPage() {

        WebElement previousRow = wait.until(
                visibilityOfElementLocated(userRows)
        );

        WebElement previousButton = wait.until(
                elementToBeClickable(previousPageButton)
        );

        previousButton.sendKeys(Keys.ENTER);

        wait.until(stalenessOf(previousRow));

        wait.until(textToBe(currentPage, "1"));
    }
}