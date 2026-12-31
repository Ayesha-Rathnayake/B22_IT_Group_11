
package pages.clients;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import pages.plants.PlantPurchasePage;

import java.math.BigDecimal;
import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public class ClientPurchasesPage extends PlantPurchasePage {

    private static final String PURCHASES_PATH =
            "/client/purchases";

    private static final By PURCHASE_ROWS =
            By.cssSelector("#purchases-body tr[data-id]");

    private static final By QUANTITY =
            By.id("quantity");

    private static final By UNIT_PRICE =
            By.id("unit-price");

    private static final By TOTAL_PRICE =
            By.id("total-price");

    private static final By PAGE_ALERT =
            By.id("page-alert");

    private static final By EMPTY_MESSAGE =
            By.cssSelector("[data-testid='purchases-empty']");

    private static final By BROWSE_PLANTS =
            By.cssSelector("[data-testid='browse-plants']");

    public ClientPurchasesPage(WebDriver driver) {
        super(driver);
    }

    // -------------------------------
    // Navigation and authentication
    // -------------------------------

    public void openPurchases() {
        open(PURCHASES_PATH);
    }

    public void waitForPath(String expectedPath) {

        wait.until(browser ->
                expectedPath.equals(path()));
    }

    public void signInAs(String username, String password) {

        WebElement usernameInput =
                visible(By.id("username"));

        WebElement passwordInput =
                visible(By.id("password"));

        usernameInput.clear();
        usernameInput.sendKeys(username);

        passwordInput.clear();
        passwordInput.sendKeys(password);

        wait.until(elementToBeClickable(
                By.id("login-submit")
        )).click();
    }

    // -------------------------------
    // Buy Plant page
    // -------------------------------

    public void openBuyPlant(int plantId) {

        open("/client/plants/" + plantId + "/buy");
    }

    public String unitPriceText() {

        return visible(UNIT_PRICE).getText();
    }

    public BigDecimal unitPriceValue() {

        return parseMoney(unitPriceText());
    }

    public String quantityValue() {

        return visible(QUANTITY)
                .getDomProperty("value");
    }

    public void enterQuantity(int quantity) {

        WebElement input = visible(QUANTITY);

        input.clear();
        input.sendKeys(String.valueOf(quantity));
    }

    public String totalPriceText() {

        return visible(TOTAL_PRICE).getText();
    }

    public BigDecimal totalPriceValue() {

        return parseMoney(totalPriceText());
    }

    public boolean quantityInputDisplayed() {

        return visible(QUANTITY).isDisplayed();
    }

    public boolean confirmButtonDisplayed() {

        return visible(
                By.id("confirm-purchase")
        ).isDisplayed();
    }

    public boolean cancelButtonDisplayed() {

        return visible(
                By.id("cancel-purchase")
        ).isDisplayed();
    }

    public String plantNotFoundMessage() {

        return visible(
                By.id("plant-not-found")
        ).getText();
    }

    public String alertMessage() {

        return visible(PAGE_ALERT).getText();
    }

    // -------------------------------
    // My Purchases table
    // -------------------------------

    public boolean purchasesTableDisplayed() {

        return visible(
                By.id("purchases-table")
        ).isDisplayed();
    }

    public List<String> purchaseColumnNames() {

        visible(By.id("purchases-table"));

        return driver.findElements(
                        By.cssSelector("#purchases-table thead th")
                ).stream()
                .map(WebElement::getText)
                .map(String::trim)
                .toList();
    }

    public int displayedPurchaseCount() {

        waitForHistoryLoaded();

        return driver.findElements(PURCHASE_ROWS)
                .size();
    }

    public void waitForHistoryLoaded() {

        wait.until(browser -> {

            boolean hasPurchases =
                    browser.findElements(PURCHASE_ROWS)
                            .stream()
                            .anyMatch(WebElement::isDisplayed);

            boolean hasEmptyMessage =
                    browser.findElements(EMPTY_MESSAGE)
                            .stream()
                            .anyMatch(WebElement::isDisplayed);

            return hasPurchases || hasEmptyMessage;
        });
    }

    private WebElement purchaseRow(long purchaseId) {

        return visible(By.cssSelector(
                "#purchases-body tr[data-id='"
                        + purchaseId + "']"
        ));
    }

    public String purchasedPlantName(long purchaseId) {

        return purchaseRow(purchaseId)
                .findElement(By.cssSelector(".plant-link"))
                .getText();
    }

    public String purchasedPlantLink(long purchaseId) {

        return purchaseRow(purchaseId)
                .findElement(By.cssSelector(".plant-link"))
                .getDomAttribute("href");
    }

    public int purchasedQuantity(long purchaseId) {

        String quantity = purchaseRow(purchaseId)
                .findElement(
                        By.cssSelector(".purchase-quantity")
                )
                .getText();

        return Integer.parseInt(
                quantity.replace(",", "").trim()
        );
    }

    public BigDecimal purchasedUnitPrice(long purchaseId) {

        String price = purchaseRow(purchaseId)
                .findElement(
                        By.cssSelector(".purchase-unit-price")
                )
                .getText();

        return parseMoney(price);
    }

    public BigDecimal purchasedTotalPrice(long purchaseId) {

        String total = purchaseRow(purchaseId)
                .findElement(
                        By.cssSelector(".purchase-total")
                )
                .getText();

        return parseMoney(total);
    }

    public String purchasedDateText(long purchaseId) {

        return purchaseRow(purchaseId)
                .findElement(
                        By.cssSelector(".purchase-date")
                )
                .getText();
    }

    public String originalPurchaseTimestamp(long purchaseId) {

        return purchaseRow(purchaseId)
                .findElement(
                        By.cssSelector(".purchase-date")
                )
                .getDomAttribute("title");
    }

    public void openPurchasePlantDetails(long purchaseId) {

        purchaseRow(purchaseId)
                .findElement(By.cssSelector(".plant-link"))
                .click();
    }

    public long firstPurchaseId() {

        WebElement firstRow = visible(PURCHASE_ROWS);

        return Long.parseLong(
                firstRow.getDomAttribute("data-id")
        );
    }

    // -------------------------------
    // Empty purchase history
    // -------------------------------

    public String emptyHistoryMessage() {

        return visible(EMPTY_MESSAGE).getText();
    }

    public boolean browsePlantsDisplayed() {

        return visible(BROWSE_PLANTS).isDisplayed();
    }

    public void clickBrowsePlants() {

        wait.until(
                elementToBeClickable(BROWSE_PLANTS)
        ).click();
    }

    // -------------------------------
    // Utility
    // -------------------------------

    private BigDecimal parseMoney(String text) {

        String normalized =
                text.replaceAll("[^0-9.\\-]", "");

        return new BigDecimal(normalized);
    }
}
