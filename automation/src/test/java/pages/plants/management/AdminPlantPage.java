package pages.plants.management;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.Select;

import java.net.URI;
import java.time.Duration;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;
import static utils.plants.PlantStoreConfig.*;

public class AdminPlantPage {

    private final WebDriver driver;
    private final WebDriverWait wait;


    // =====================================================
    // SELENIUM LOCATORS
    // =====================================================

    private final By usernameInput =
            By.id("username");

    private final By passwordInput =
            By.id("password");

    private final By loginButton =
            By.id("login-submit");

    private final By pageTitle =
            By.cssSelector("[data-testid='page-title']");

    private final By searchInput =
            By.cssSelector("[data-testid='plant-search']");

    private final By searchButton =
            By.cssSelector("[data-testid='plant-search-button']");

    private final By listSummary =
            By.id("list-summary");

    private final By plantRows =
            By.cssSelector("#plants-body tr[data-id]");

    private final By nextPageButton =
            By.cssSelector(
                    "#pagination button[aria-label='Next page']"
            );

    private final By currentPageButton =
            By.cssSelector(
                    "#pagination button[aria-current='page']"
            );

    private final By categoryFilter =
            By.cssSelector("[data-testid='plant-category-filter']");

    private final By emptyPlantsMessage =
            By.cssSelector("[data-testid='plants-empty']");

    private final By plantNames =
            By.cssSelector("#plants-body .plant-name");

    private final By priceHeader =
            By.cssSelector("th[data-sort='price']");

    private final By priceSortButton =
            By.cssSelector("th[data-sort='price'] button");

    private final By plantPrices =
            By.cssSelector("#plants-body .plant-price");

    private final By addPlantButton =
            By.cssSelector("[data-testid='add-plant']");

    private final By addPlantForm =
            By.cssSelector("[data-testid='plant-form']");

    private final By plantCategoryDropdown =
            By.cssSelector("[data-testid='plant-category']");

    private final By plantNameInput =
            By.id("name");

    private final By plantPriceInput =
            By.id("price");

    private final By plantQuantityInput =
            By.id("quantity");

    private final By savePlantButton =
            By.cssSelector("[data-testid='plant-save']");

    private final By successMessage =
            By.cssSelector(
                    "#page-alert .alert-success .alert-text"
            );

    private final By dangerMessage =
            By.cssSelector(
                    "#page-alert .alert-danger .alert-text"
            );

    private final By confirmationDialog =
            By.cssSelector("[data-testid='confirm-dialog']");

    private final By confirmationMessage =
            By.cssSelector("[data-testid='confirm-message']");

    private final By confirmDeleteButton =
            By.cssSelector("[data-testid='confirm-ok']");


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public AdminPlantPage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(15)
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


    // =====================================================
    // RETRIEVE CURRENT PAGE PATH
    // =====================================================

    public String getCurrentPath() {

        return URI.create(driver.getCurrentUrl())
                .getPath();
    }


    // =====================================================
    // OPEN PLANTS PAGE
    // =====================================================

    public void openPlantsPage() {

        driver.get(BASE_URL + "/admin/plants");

        wait.until(
                visibilityOfElementLocated(pageTitle)
        );

        wait.until(webDriver ->
                !webDriver.findElement(listSummary)
                        .getText().isBlank()
                        || webDriver.findElements(emptyPlantsMessage)
                        .stream()
                        .anyMatch(WebElement::isDisplayed)
        );
    }


    // =====================================================
    // RETRIEVE PAGE TITLE
    // =====================================================

    public String getPageTitle() {

        return wait.until(
                visibilityOfElementLocated(pageTitle)
        ).getText();
    }


    // =====================================================
    // SEARCH FOR A PLANT
    // =====================================================

    public void searchPlant(String plantName) {

        WebElement oldRow = wait.until(
                presenceOfElementLocated(
                        By.cssSelector("#plants-body tr")
                )
        );

        WebElement search = wait.until(
                visibilityOfElementLocated(searchInput)
        );

        search.clear();
        search.sendKeys(plantName);

        wait.until(
                elementToBeClickable(searchButton)
        ).click();

        wait.until(stalenessOf(oldRow));
    }


    // =====================================================
    // LOCATE A SPECIFIC PLANT ROW
    // =====================================================

    public WebElement getPlantRow(int plantId) {

        By rowLocator = By.cssSelector(
                "#plants-body tr[data-id='" + plantId + "']"
        );

        return wait.until(
                visibilityOfElementLocated(rowLocator)
        );
    }


    // =====================================================
    // RETRIEVE DISPLAYED PLANT NAME
    // =====================================================

    public String getPlantName(int plantId) {

        return getPlantRow(plantId)
                .findElement(By.cssSelector(".plant-name"))
                .getText();
    }


    // =====================================================
    // RETRIEVE DISPLAYED PLANT QUANTITY
    // =====================================================

    public int getPlantQuantity(int plantId) {

        String quantity = getPlantRow(plantId)
                .findElement(By.cssSelector(".quantity-value"))
                .getText();

        return Integer.parseInt(
                quantity.replace(",", "").trim()
        );
    }


    // =====================================================
    // RETRIEVE DISPLAYED PLANT PRICE
    // =====================================================

    public BigDecimal getPlantPrice(int plantId) {

        String price = getPlantRow(plantId)
                .findElement(By.cssSelector(".plant-price"))
                .getText();

        return new BigDecimal(
                price.replace(",", "").trim()
        );
    }


    // =====================================================
    // RETRIEVE DISPLAYED PLANT SUBCATEGORY
    // =====================================================

    public String getPlantSubcategory(int plantId) {

        return getPlantRow(plantId)
                .findElement(By.cssSelector(".category-sub"))
                .getText();
    }


    // =====================================================
    // PM-UI-001, PM-UI-017 - CHECK LOW STOCK BADGE
    // =====================================================

    public boolean isLowBadgeDisplayed(int plantId) {

        return getPlantRow(plantId)
                .findElements(By.cssSelector(".badge-low"))
                .stream()
                .anyMatch(element ->
                        element.isDisplayed()
                                && element.getText().equals("Low")
                );
    }


    // =====================================================
    // PM-UI-002 - RETRIEVE TOTAL PLANT COUNT
    // =====================================================

    public int getDisplayedTotalPlants() {

        String summary = wait.until(
                visibilityOfElementLocated(listSummary)
        ).getText();

        Matcher matcher = Pattern.compile(
                "\\bof\\s+(\\d+)\\s+plants?\\b"
        ).matcher(summary);

        if (!matcher.find()) {

            throw new AssertionError(
                    "Unable to read total plant count: " + summary
            );
        }

        return Integer.parseInt(matcher.group(1));
    }


    // =====================================================
    // PM-UI-002 - RETRIEVE PLANT IDS ON CURRENT PAGE
    // =====================================================

    public List<Integer> getCurrentPagePlantIds() {

        return driver.findElements(plantRows)
                .stream()
                .map(row -> Integer.parseInt(
                        row.getDomAttribute("data-id")
                ))
                .toList();
    }


    // =====================================================
    // PM-UI-002 - RETRIEVE LIST SUMMARY
    // =====================================================

    public String getListSummary() {

        return driver.findElement(listSummary)
                .getText();
    }


    // =====================================================
    // PM-UI-002 - CHECK NEXT PAGE BUTTON
    // =====================================================

    public boolean hasNextPage() {

        return driver.findElements(nextPageButton)
                .stream()
                .anyMatch(button ->
                        button.isDisplayed()
                                && button.isEnabled()
                );
    }


    // =====================================================
    // PM-UI-002 - RETRIEVE CURRENT PAGE NUMBER
    // =====================================================

    public int getCurrentPageNumber() {

        String pageNumber = wait.until(
                visibilityOfElementLocated(currentPageButton)
        ).getText();

        return Integer.parseInt(pageNumber);
    }


    // =====================================================
    // PM-UI-002 - NAVIGATE TO NEXT PAGE
    // =====================================================

    public void goToNextPage() {

        int expectedPage = getCurrentPageNumber() + 1;

        WebElement currentRow = wait.until(
                presenceOfElementLocated(plantRows)
        );

        wait.until(webDriver -> {

            try {

                WebElement nextButton =
                        webDriver.findElement(nextPageButton);

                if (!nextButton.isDisplayed()
                        || !nextButton.isEnabled()) {

                    return false;
                }

                ((JavascriptExecutor) webDriver).executeScript(
                        "arguments[0].scrollIntoView(" +
                                "{block: 'center', inline: 'nearest'});",
                        nextButton
                );

                nextButton.click();

                return true;

            } catch (ElementClickInterceptedException |
                     StaleElementReferenceException exception) {

                return false;
            }
        });

        wait.until(stalenessOf(currentRow));

        wait.until(webDriver ->
                webDriver.findElements(currentPageButton)
                        .stream()
                        .anyMatch(button ->
                                button.getText().equals(
                                        String.valueOf(expectedPage)
                                )
                        )
        );

        System.out.println(
                "Successfully navigated to page " + expectedPage
        );
    }


    // =====================================================
    // PM-UI-003 - RETRIEVE DISPLAYED PLANT NAMES
    // =====================================================

    public List<String> getDisplayedPlantNames() {

        return driver.findElements(plantNames)
                .stream()
                .map(WebElement::getText)
                .toList();
    }


    // =====================================================
    // PM-UI-004 - CHECK EMPTY SEARCH RESULT
    // =====================================================

    public boolean isNoPlantsMessageDisplayed() {

        return driver.findElements(emptyPlantsMessage)
                .stream()
                .anyMatch(element ->
                        element.isDisplayed()
                                && element.getText()
                                .equals("No plants found")
                );
    }


    // =====================================================
    // PM-UI-005 - FILTER BY MAIN CATEGORY
    // =====================================================

    public void filterByMainCategory(String categoryName) {

        WebElement oldRow = wait.until(
                presenceOfElementLocated(
                        By.cssSelector("#plants-body tr")
                )
        );

        WebElement dropdown = wait.until(
                elementToBeClickable(categoryFilter)
        );

        Select categoryDropdown = new Select(dropdown);

        categoryDropdown.selectByVisibleText(
                "All " + categoryName
        );

        wait.until(stalenessOf(oldRow));
    }


    // =====================================================
    // PM-UI-005 - RETRIEVE DISPLAYED MAIN CATEGORIES
    // =====================================================

    public List<String> getDisplayedMainCategories() {

        return driver.findElements(plantRows)
                .stream()
                .map(row -> row.findElement(
                        By.cssSelector(".category-main")
                ).getText())
                .toList();
    }


    // =====================================================
    // PM-UI-006 - SORT PLANTS BY PRICE
    // =====================================================

    public void sortPlantsByPriceAscending() {

        WebElement oldRow = wait.until(
                presenceOfElementLocated(plantRows)
        );

        wait.until(
                elementToBeClickable(priceSortButton)
        ).click();

        wait.until(stalenessOf(oldRow));

        wait.until(
                attributeToBe(
                        priceHeader,
                        "aria-sort",
                        "ascending"
                )
        );
    }


    // =====================================================
    // PM-UI-006 - RETRIEVE DISPLAYED PRICES
    // =====================================================

    public List<BigDecimal> getDisplayedPlantPrices() {

        return driver.findElements(plantPrices)
                .stream()
                .map(WebElement::getText)
                .map(text -> text.replace(",", "").trim())
                .map(BigDecimal::new)
                .toList();
    }


    // =====================================================
    // READ SELECTABLE CATEGORY OPTIONS FROM THE UI
    // =====================================================

    private Map<String, String> readCategoryOptions(By locator) {

        Map<String, String> categories =
                new LinkedHashMap<>();

        for (WebElement option : driver.findElements(locator)) {

            String value = option.getDomAttribute("value");

            if (value != null
                    && !value.isBlank()
                    && option.isEnabled()) {

                categories.put(value, option.getText().trim());
            }
        }

        return categories;
    }


    // =====================================================
    // PM-UI-007 - RETRIEVE MAIN CATEGORY OPTIONS
    // =====================================================

    public Map<String, String> getMainCategoryOptions() {

        return readCategoryOptions(
                By.cssSelector(
                        "[data-testid='plant-category-filter'] " +
                                "optgroup > option:first-child"
                )
        );
    }


    // =====================================================
    // PM-UI-007 - RETRIEVE SUBCATEGORY OPTIONS
    // =====================================================

    public Map<String, String> getSubcategoryOptions() {

        return readCategoryOptions(
                By.cssSelector(
                        "[data-testid='plant-category-filter'] " +
                                "optgroup > option:not(:first-child)"
                )
        );
    }


    // =====================================================
    // OPEN ADD PLANT FORM
    // =====================================================

    public void openAddPlantForm() {

        wait.until(
                elementToBeClickable(addPlantButton)
        ).click();

        wait.until(
                visibilityOfElementLocated(addPlantForm)
        );

        wait.until(
                visibilityOfElementLocated(plantCategoryDropdown)
        );
    }


    // =====================================================
    // PM-UI-007 - RETRIEVE ADD PLANT CATEGORY OPTIONS
    // =====================================================

    public Map<String, String> getAddPlantCategoryOptions() {

        wait.until(
                visibilityOfElementLocated(plantCategoryDropdown)
        );

        return readCategoryOptions(
                By.cssSelector(
                        "[data-testid='plant-category'] option"
                )
        );
    }


    // =====================================================
    // ENTER FORM INPUT VALUE
    // =====================================================

    private void enterInputValue(By locator, String value) {

        WebElement input = wait.until(
                visibilityOfElementLocated(locator)
        );

        input.clear();
        input.sendKeys(value);
    }


    // =====================================================
    // PM-UI-008 TO PM-UI-012, PM-UI-016
    // ENTER ADD PLANT DETAILS
    // =====================================================

    public void enterPlantDetails(
            String name,
            int categoryId,
            String price,
            String quantity) {

        enterInputValue(
                plantNameInput,
                name
        );

        WebElement category = wait.until(
                visibilityOfElementLocated(plantCategoryDropdown)
        );

        new Select(category).selectByValue(
                String.valueOf(categoryId)
        );

        enterInputValue(
                plantPriceInput,
                price
        );

        enterInputValue(
                plantQuantityInput,
                quantity
        );
    }


    // =====================================================
    // CLICK SAVE PLANT
    // =====================================================

    public void clickSavePlant() {

        WebElement saveButton = wait.until(
                elementToBeClickable(savePlantButton)
        );

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});",
                saveButton
        );

        saveButton.click();
    }


    // =====================================================
    // WAIT FOR FORM SUBMISSION RESULT
    // =====================================================

    public void waitForPlantFormOutcome() {

        wait.until(webDriver -> {

            try {

                if (getCurrentPath().equals("/admin/plants")) {

                    return true;
                }

                boolean fieldError =
                        webDriver.findElements(
                                        By.cssSelector(".invalid-feedback")
                                )
                                .stream()
                                .anyMatch(element ->
                                        element.isDisplayed()
                                                && !element.getText().isBlank()
                                );

                boolean errorAlert =
                        webDriver.findElements(dangerMessage)
                                .stream()
                                .anyMatch(element ->
                                        element.isDisplayed()
                                                && !element.getText().isBlank()
                                );

                return fieldError || errorAlert;

            } catch (StaleElementReferenceException exception) {

                return false;
            }
        });
    }


    // =====================================================
    // RETRIEVE SUCCESS MESSAGE
    // =====================================================

    public String getSuccessMessage() {

        return wait.until(
                visibilityOfElementLocated(successMessage)
        ).getText();
    }


    // =====================================================
    // RETRIEVE VALIDATION ERROR
    // =====================================================

    public String getPlantFormError(String field) {

        for (WebElement error :
                driver.findElements(By.id(field + "-error"))) {

            if (error.isDisplayed()
                    && !error.getText().isBlank()) {

                return error.getText();
            }
        }

        for (WebElement error :
                driver.findElements(dangerMessage)) {

            if (error.isDisplayed()) {

                return error.getText();
            }
        }

        return "";
    }


    // =====================================================
    // PM-UI-013 - OPEN EDIT PLANT FORM
    // =====================================================

    public void openEditPlantForm(int plantId) {

        WebElement editButton = getPlantRow(plantId)
                .findElement(By.cssSelector(".btn-edit"));

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});",
                editButton
        );

        wait.until(
                elementToBeClickable(editButton)
        ).click();

        wait.until(
                visibilityOfElementLocated(addPlantForm)
        );

        wait.until(
                visibilityOfElementLocated(plantCategoryDropdown)
        );
    }


    // =====================================================
    // PM-UI-013 - UPDATE PRICE AND QUANTITY
    // =====================================================

    public void updatePlantPriceAndQuantity(
            String price,
            String quantity) {

        enterInputValue(
                plantPriceInput,
                price
        );

        enterInputValue(
                plantQuantityInput,
                quantity
        );
    }


    // =====================================================
    // PM-UI-014, PM-UI-015 - CLICK DELETE PLANT
    // =====================================================

    public void clickDeletePlant(int plantId) {

        WebElement deleteButton = getPlantRow(plantId)
                .findElement(By.cssSelector(".btn-delete"));

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});",
                deleteButton
        );

        wait.until(
                elementToBeClickable(deleteButton)
        ).click();

        wait.until(
                visibilityOfElementLocated(confirmationDialog)
        );
    }


    // =====================================================
    // RETRIEVE DELETE CONFIRMATION MESSAGE
    // =====================================================

    public String getDeleteConfirmationMessage() {

        return wait.until(
                visibilityOfElementLocated(confirmationMessage)
        ).getText();
    }


    // =====================================================
    // PM-UI-014, PM-UI-015 - CONFIRM PLANT DELETION
    // =====================================================

    public void confirmPlantDeletion(int plantId) {

        WebElement oldRow = getPlantRow(plantId);

        wait.until(
                elementToBeClickable(confirmDeleteButton)
        ).click();

        wait.until(
                invisibilityOfElementLocated(confirmationDialog)
        );

        wait.until(
                or(
                        visibilityOfElementLocated(successMessage),
                        visibilityOfElementLocated(dangerMessage)
                )
        );

        wait.until(stalenessOf(oldRow));
    }


    // =====================================================
    // PM-UI-015 - RETRIEVE DELETE ERROR MESSAGE
    // =====================================================

    public String getDangerMessage() {

        return driver.findElements(dangerMessage)
                .stream()
                .filter(WebElement::isDisplayed)
                .map(WebElement::getText)
                .findFirst()
                .orElse("");
    }
}