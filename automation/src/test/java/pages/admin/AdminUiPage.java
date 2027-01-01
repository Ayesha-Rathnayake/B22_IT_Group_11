package pages.admin;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;
import static utils.plants.PlantStoreConfig.BASE_URL;

public class AdminUiPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By userRows =
            By.cssSelector("#users-body tr[data-id]");

    private final By confirmationDialog =
            By.cssSelector("[data-testid='confirm-dialog']");

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public AdminUiPage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver, Duration.ofSeconds(15)
        );

        wait.ignoring(StaleElementReferenceException.class);
    }

    // =====================================================
    // COMMON PAGE METHODS
    // =====================================================

    private By testId(String value) {

        return By.cssSelector(
                "[data-testid='" + value + "']"
        );
    }

    public void open(String page, String title) {

        driver.get(BASE_URL + "/admin/" + page);

        wait.until(
                textToBe(testId("page-title"), title)
        );
    }

    public String path() {

        return URI.create(driver.getCurrentUrl())
                .getPath();
    }

    public String pageTitle() {

        return wait.until(
                visibilityOfElementLocated(
                        testId("page-title")
                )
        ).getText();
    }

    private void activate(By locator) {

        wait.until(
                elementToBeClickable(locator)
        ).sendKeys(Keys.ENTER);
    }

    private void waitForTable(
            String bodyId, String emptyTestId) {

        wait.until(webDriver ->

                !webDriver.findElements(
                        By.cssSelector(
                                "#" + bodyId + " tr[data-id]"
                        )
                ).isEmpty()

                        || webDriver.findElements(
                        testId(emptyTestId)
                ).stream().anyMatch(WebElement::isDisplayed)
        );
    }

    // =====================================================
    // OPEN USER MANAGEMENT PAGE
    // =====================================================

    public void openUsers() {

        open("users", "Users");

        waitForTable("users-body", "users-empty");
    }

    public String searchValue() {

        return driver.findElement(
                By.id("search")
        ).getDomProperty("value");
    }

    public String statusFilter() {

        return new Select(
                driver.findElement(By.id("status"))
        ).getFirstSelectedOption()
                .getDomAttribute("value");
    }

    private WebElement firstBodyRow() {

        return wait.until(
                presenceOfElementLocated(
                        By.cssSelector("#users-body tr")
                )
        );
    }

    private void waitForReload(WebElement previousRow) {

        wait.until(stalenessOf(previousRow));

        waitForTable("users-body", "users-empty");
    }

    // =====================================================
    // UM-UI-003 TO UM-UI-005 - USER SEARCH
    // =====================================================

    public void search(String value) {

        WebElement previousRow = firstBodyRow();

        WebElement searchInput = wait.until(
                visibilityOfElementLocated(
                        By.id("search")
                )
        );

        searchInput.clear();

        if (!value.isEmpty()) {
            searchInput.sendKeys(value);
        }

        activate(testId("user-search-button"));

        waitForReload(previousRow);
    }

    public List<String> usernames() {

        waitForTable("users-body", "users-empty");

        return driver.findElements(userRows)
                .stream()
                .map(row -> row.findElement(
                        By.cssSelector(".user-username")
                ).getText())
                .toList();
    }

    public String emptyMessage() {

        return wait.until(
                visibilityOfElementLocated(
                        testId("users-empty")
                )
        ).getText();
    }

    private WebElement userRow(String username) {

        return wait.until(webDriver ->

                webDriver.findElements(userRows)
                        .stream()
                        .filter(row -> username.equals(
                                row.findElement(
                                        By.cssSelector(
                                                ".user-username"
                                        )
                                ).getText()
                        ))
                        .findFirst()
                        .orElse(null)
        );
    }

    public String email(String username) {

        return userRow(username)
                .findElement(By.cssSelector(".user-email"))
                .getText();
    }

    // =====================================================
    // UM-UI-006 AND UM-UI-007 - STATUS FILTERING
    // =====================================================

    public void filter(String value) {

        WebElement previousRow = firstBodyRow();

        Select statusSelect = new Select(
                wait.until(
                        visibilityOfElementLocated(
                                By.id("status")
                        )
                )
        );

        statusSelect.selectByValue(value);

        waitForReload(previousRow);
    }

    public String status(String username) {

        return userRow(username)
                .findElement(
                        By.cssSelector(".user-status")
                )
                .getText();
    }

    public boolean badge(
            String username, String type) {

        return userRow(username)
                .findElements(
                        By.cssSelector(
                                ".user-status .text-bg-" + type
                        )
                )
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public boolean action(
            String username, String action) {

        return userRow(username)
                .findElements(
                        By.cssSelector(".btn-" + action)
                )
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    // =====================================================
    // UM-UI-008 AND UM-UI-009 - SORTING
    // =====================================================

    public String sortDirection(String field) {

        return driver.findElement(
                By.cssSelector(
                        "#users-table th[data-sort='"
                                + field + "']"
                )
        ).getDomAttribute("aria-sort");
    }

    public void sortUsername(String direction) {

        if (direction.equals(sortDirection("username"))) {
            return;
        }

        WebElement previousRow = firstBodyRow();

        activate(
                By.cssSelector(
                        "#users-table th[data-sort='username'] button"
                )
        );

        waitForReload(previousRow);

        wait.until(webDriver ->
                direction.equals(sortDirection("username"))
        );
    }

    public List<String> registeredDates() {

        return driver.findElements(userRows)
                .stream()
                .map(row -> row.findElement(
                        By.cssSelector(".user-registered")
                ).getText())
                .toList();
    }

    // =====================================================
    // UM-UI-010 TO UM-UI-012 - ACCOUNT ACTIONS
    // =====================================================

    public Map<String, String> userDetails(
            String username) {

        Map<String, String> details =
                new LinkedHashMap<>();

        for (String column : List.of(
                "username",
                "fullname",
                "email",
                "registered",
                "status"
        )) {

            details.put(
                    column,
                    userRow(username)
                            .findElement(
                                    By.cssSelector(
                                            ".user-" + column
                                    )
                            )
                            .getText()
            );
        }

        return details;
    }

    public void requestDeactivate(String username) {

        userRow(username)
                .findElement(
                        By.cssSelector(".btn-deactivate")
                )
                .sendKeys(Keys.ENTER);

        wait.until(
                visibilityOfElementLocated(
                        confirmationDialog
                )
        );
    }

    public String confirmation() {

        return wait.until(
                visibilityOfElementLocated(
                        testId("confirm-message")
                )
        ).getText();
    }

    public void confirmDeactivate() {

        activate(testId("confirm-ok"));

        wait.until(
                invisibilityOfElementLocated(
                        confirmationDialog
                )
        );
    }

    public void cancelDeactivate() {

        activate(testId("confirm-cancel"));

        wait.until(
                invisibilityOfElementLocated(
                        confirmationDialog
                )
        );
    }

    public void requestActivate(String username) {

        userRow(username)
                .findElement(
                        By.cssSelector(".btn-activate")
                )
                .sendKeys(Keys.ENTER);
    }

    public boolean confirmationVisible() {

        return driver.findElements(confirmationDialog)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public String successMessage() {

        return wait.until(
                visibilityOfElementLocated(
                        By.cssSelector(
                                "#page-alert .alert-success .alert-text"
                        )
                )
        ).getText().trim();
    }

    public boolean successVisible() {

        return driver.findElements(
                        By.cssSelector(
                                "#page-alert .alert-success"
                        )
                )
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public void waitStatus(
            String username, String expectedStatus) {

        wait.until(webDriver ->
                expectedStatus.equals(status(username))
        );
    }

    // =====================================================
    // AD-UI-013 - CATEGORY MANAGEMENT RECORDS
    // =====================================================

    public Map<String, String> categories() {

        open("categories", "Categories");

        waitForTable(
                "categories-body",
                "categories-empty"
        );

        Map<String, String> records =
                new LinkedHashMap<>();

        for (WebElement row : driver.findElements(
                By.cssSelector("#categories-body tr[data-id]")
        )) {

            String name = row.findElement(
                    By.cssSelector(".category-name")
            ).getText();

            String parent = row.findElement(
                    By.cssSelector(".category-parent")
            ).getText();

            records.put(name, parent);
        }

        return records;
    }

    // =====================================================
    // AD-UI-014 - PLANT MANAGEMENT RECORDS
    // =====================================================

    public Map<String, Integer> plantQuantities() {

        open("plants", "Plants");

        waitForTable("plants-body", "plants-empty");

        Map<String, Integer> records =
                new LinkedHashMap<>();

        for (WebElement row : driver.findElements(
                By.cssSelector("#plants-body tr[data-id]")
        )) {

            String name = row.findElement(
                    By.cssSelector(".plant-name")
            ).getText();

            int quantity = Integer.parseInt(
                    row.findElement(
                            By.cssSelector(".quantity-value")
                    ).getText().replace(",", "")
            );

            records.put(name, quantity);
        }

        return records;
    }

    // =====================================================
    // AD-UI-015 - SALES MANAGEMENT RECORDS
    // =====================================================

    public record SaleRow(
            String customer,
            String type,
            BigDecimal total
    ) {}

    public List<SaleRow> sales() {

        open("sales", "Sales");

        waitForTable("sales-body", "sales-empty");

        return driver.findElements(
                        By.cssSelector(
                                "#sales-body tr[data-id]"
                        )
                )
                .stream()
                .map(row -> new SaleRow(

                        row.findElement(
                                By.cssSelector(".sale-customer")
                        ).getText(),

                        row.findElements(
                                By.cssSelector(".customer-admin")
                        ).isEmpty() ? "CLIENT" : "ADMIN",

                        new BigDecimal(
                                row.findElement(
                                        By.cssSelector(".sale-total")
                                ).getText().replace(",", "")
                        )
                ))
                .toList();
    }

    // =====================================================
    // DASHBOARD SUMMARY
    // =====================================================

    public void openDashboard() {

        open("dashboard", "Dashboard");
    }

    public String dashboardValue(String metric) {

        By locator = testId("dashboard-" + metric);

        return wait.until(webDriver -> {

            String value = webDriver.findElement(locator)
                    .getText().trim();

            return value.matches("[0-9][0-9,.]*")
                    ? value : null;
        });
    }

    // =====================================================
    // AD-UI-016 - VIEW USERS NAVIGATION
    // =====================================================

    public String dashboardCardTitle() {

        return wait.until(
                visibilityOfElementLocated(
                        By.cssSelector(
                                "#card-users .card-title"
                        )
                )
        ).getText();
    }

    public void viewUsers() {

        activate(testId("dashboard-link-users"));

        wait.until(webDriver ->
                !path().equals("/admin/dashboard")
        );
    }
}