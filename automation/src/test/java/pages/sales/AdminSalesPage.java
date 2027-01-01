package pages.sales;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.time.Duration;
import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;
import static utils.plants.PlantStoreConfig.BASE_URL;

/** Page object for the Admin dashboard header, sales list and Sell Plant form. */
public final class AdminSalesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Login, page-alert, table-row and confirmation conventions follow the team's existing AdminPlantPage.
    // Sales-specific selectors are centralized here for checking against the local application's DOM.
    private static final By PLANT = By.cssSelector("#plantId, #plant-id, select[name='plantId'], [data-testid='sale-plant'], [data-testid='sale-plant-select'], form select");
    private static final By QUANTITY = By.cssSelector("#quantity, input[name='quantity'], [data-testid='sale-quantity']");
    private static final By SELL = By.xpath("//button[normalize-space()='Sell' or normalize-space()='Sell Plant' or @data-testid='sale-submit' or @data-testid='sale-sell']");
    private static final By CANCEL = By.xpath("//*[self::button or self::a][normalize-space()='Cancel']");
    private static final By BODY = By.cssSelector("#sales-body, [data-testid='sales-body'], table tbody");
    private static final By ROWS = By.cssSelector("#sales-body tr[data-id], [data-testid='sales-body'] tr[data-id], table tbody tr");
    private static final By SEARCH = By.cssSelector("[data-testid='sales-search'], [data-testid='sale-search'], input[placeholder='Plant name or username'], input[name='search']");
    private static final By SEARCH_BUTTON = By.xpath("//button[normalize-space()='Search' or @data-testid='sales-search-button' or @data-testid='sale-search-button']");
    private static final By CUSTOMER_TYPE = By.cssSelector("[data-testid='sales-customer-type'], [data-testid='sale-customer-type'], #customerType, #customer-type, select[name='customerType']");
    private static final By FROM = By.cssSelector("#soldFrom, #sold-from, input[name='soldFrom'], [data-testid='sales-sold-from']");
    private static final By TO = By.cssSelector("#soldTo, #sold-to, input[name='soldTo'], [data-testid='sales-sold-to']");
    private static final By SUCCESS = By.cssSelector("#page-alert .alert-success .alert-text, .alert-success");
    private static final By DANGER = By.cssSelector("#page-alert .alert-danger .alert-text, .alert-danger");
    private static final By EMPTY = By.xpath("//*[normalize-space()='No sales found' and not(*)]");
    private static final By CONFIRM = By.cssSelector("[data-testid='confirm-ok']");
    private static final By CONFIRM_DIALOG = By.cssSelector("[data-testid='confirm-dialog']");

    public AdminSalesPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    public void openSell() {
        driver.get(BASE_URL + "/admin/sales/new");
        wait.until(visibilityOfElementLocated(PLANT));
        wait.until(d -> {
            List<WebElement> options = new Select(d.findElement(PLANT)).getOptions();
            return options.stream().anyMatch(o -> !o.getDomProperty("value").isBlank())
                    || visible(By.xpath("//*[contains(normalize-space(),'No plants in stock.') and not(*)]"));
        });
    }

    public void openList() {
        driver.get(BASE_URL + "/admin/sales");
        waitUntilListReady();
    }

    private void waitUntilListReady() {
        wait.until(presenceOfElementLocated(BODY));
        wait.until(d -> !rows().isEmpty() || visible(EMPTY) || visible(DANGER));
    }

    public String path() {
        return URI.create(driver.getCurrentUrl()).getPath();
    }

    public void choosePlant(Integer id) {
        Select select = new Select(wait.until(visibilityOfElementLocated(PLANT)));
        if (id == null) select.selectByIndex(0);
        else select.selectByValue(Integer.toString(id));
    }

    public List<String> plantOptions() {
        return new Select(wait.until(visibilityOfElementLocated(PLANT))).getOptions().stream()
                .filter(o -> !o.getDomProperty("value").isBlank())
                .map(WebElement::getText).toList();
    }

    public void quantity(String value) {
        WebElement input = wait.until(visibilityOfElementLocated(QUANTITY));
        input.clear();
        if (!value.isEmpty()) input.sendKeys(value);
    }

    public void sell() {
        wait.until(elementToBeClickable(SELL)).click();
    }

    public void cancel() {
        wait.until(elementToBeClickable(CANCEL)).click();
        wait.until(d -> "/admin/sales".equals(path()));
        waitUntilListReady();
    }

    public String successMessage() {
        return wait.until(visibilityOfElementLocated(SUCCESS)).getText();
    }

    public void awaitSalesList() {
        wait.until(d -> "/admin/sales".equals(path()));
        waitUntilListReady();
    }

    public String fieldError(String field) {
        String alternate = field.equals("plantId") ? ", #plant-id-error, #plant-error" : "";
        By error = By.cssSelector("#" + field + "-error, #" + field + "Error, #" + field + "_error, [data-testid='" + field + "-error']" + alternate);
        return wait.until(d -> d.findElements(error).stream()
                .filter(WebElement::isDisplayed).map(WebElement::getText)
                .filter(t -> !t.isBlank()).findFirst().orElse(null));
    }

    public List<WebElement> rows() {
        return driver.findElements(ROWS).stream().filter(WebElement::isDisplayed)
                .filter(row -> row.findElements(By.tagName("td")).size() >= 5).toList();
    }

    public List<String> headers() {
        return driver.findElements(By.cssSelector("table thead th")).stream()
                .map(WebElement::getText).map(String::trim).toList();
    }

    public List<String> cells(WebElement row) {
        return row.findElements(By.tagName("td")).stream().map(WebElement::getText).toList();
    }

    public WebElement rowForPlant(String name) {
        return wait.until(d -> rows().stream().filter(r -> !cells(r).isEmpty() && cells(r).getFirst().equals(name))
                .findFirst().orElse(null));
    }

    public void search(String value) {
        WebElement old = firstBodyRow();
        WebElement input = wait.until(visibilityOfElementLocated(SEARCH));
        input.clear();
        input.sendKeys(value);
        List<WebElement> buttons = driver.findElements(SEARCH_BUTTON);
        if (!buttons.isEmpty() && buttons.getFirst().isDisplayed()) buttons.getFirst().click();
        else input.sendKeys(org.openqa.selenium.Keys.ENTER);
        waitForRefresh(old);
    }

    public void filterCustomer(String type) {
        WebElement old = firstBodyRow();
        Select customer = new Select(wait.until(visibilityOfElementLocated(CUSTOMER_TYPE)));
        customer.selectByVisibleText(type);
        waitForRefresh(old);
    }

    private WebElement firstBodyRow() {
        List<WebElement> found = driver.findElement(BODY).findElements(By.tagName("tr"));
        return found.isEmpty() ? null : found.getFirst();
    }

    private void waitForRefresh(WebElement oldRow) {
        if (oldRow != null) wait.until(or(stalenessOf(oldRow), visibilityOfElementLocated(DANGER)));
        waitUntilListReady();
    }

    public void dates(String from, String to, boolean validRange) {
        // Set ISO values through the actual HTML date controls and dispatch normal browser events.
        WebElement previous = firstBodyRow();
        WebElement fromInput = dateField(FROM, 0);
        WebElement toInput = dateField(TO, 1);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].value=arguments[2]; arguments[1].value=arguments[3];"
                        + "arguments[1].dispatchEvent(new Event('input',{bubbles:true}));"
                        + "arguments[1].dispatchEvent(new Event('change',{bubbles:true}));"
                        + "arguments[0].dispatchEvent(new Event('input',{bubbles:true}));"
                        + "arguments[0].dispatchEvent(new Event('change',{bubbles:true}));",
                fromInput, toInput, from, to);
                wait.until(elementToBeClickable(SEARCH_BUTTON)).click();
        if (validRange) {
            if (previous != null) wait.until(or(stalenessOf(previous), visibilityOfElementLocated(DANGER)));
            wait.until(d -> visible(EMPTY) || visible(DANGER));
        }
    }

    private WebElement dateField(By selector, int index) {
        return wait.until(d -> {
            List<WebElement> matching = d.findElements(selector).stream().filter(WebElement::isDisplayed).toList();
            if (!matching.isEmpty()) return matching.getFirst();
            List<WebElement> dates = d.findElements(By.cssSelector("input[type='date']")).stream().filter(WebElement::isDisplayed).toList();
            return dates.size() > index ? dates.get(index) : null;
        });
    }

    public String soldToError() {
        By error = By.cssSelector("#soldTo-error, #sold-to-error, #soldToError, [data-testid='sold-to-error']");
        String expected = "\"Sold to\" must be on or after \"Sold from\"";
        return wait.until(d -> {
            String text = d.findElements(error).stream().filter(WebElement::isDisplayed)
                    .map(WebElement::getText).filter(s -> !s.isBlank()).findFirst().orElse(null);
            if (text != null) return text;
            return d.findElements(By.xpath("//*[normalize-space()='" + expected + "' and not(*)]"))
                    .stream().filter(WebElement::isDisplayed).map(WebElement::getText).findFirst().orElse(null);
        });
    }

    public String errorMessage() {
        return driver.findElements(DANGER).stream().filter(WebElement::isDisplayed)
                .map(WebElement::getText).findFirst().orElse("");
    }

    public boolean emptyResult() {
        return visible(EMPTY);
    }

    private boolean visible(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    public void deleteSale(String plant) {
        WebElement row = rowForPlant(plant);
        WebElement delete = row.findElement(By.cssSelector(".btn-delete, [data-testid='sale-delete'], button[title='Delete'], button[aria-label='Delete']"));
        wait.until(elementToBeClickable(delete)).click();
        // Existing app uses a confirmation modal; support a native prompt if exposed instead.
        try {
            driver.switchTo().alert().accept();
        } catch (NoAlertPresentException e) {
            wait.until(visibilityOfElementLocated(CONFIRM_DIALOG));
            wait.until(elementToBeClickable(CONFIRM)).click();
        }
        wait.until(stalenessOf(row));
    }

    public String adminHeader() {
        By brand = By.cssSelector("[data-testid='app-name'], [data-testid='header-app-name'], .navbar-brand, .app-brand, header a, nav a, header, nav");
        return wait.until(d -> d.findElements(brand).stream().filter(WebElement::isDisplayed)
                .map(WebElement::getText).map(String::trim)
                .filter(s -> s.contains("QA Training App") || s.contains("QA Traning App"))
                .map(s -> s.lines().filter(line -> line.contains("QA Training App") || line.contains("QA Traning App")).findFirst().orElse(s))
                .findFirst().orElse(null));
    }
}
