package pages.categories;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.time.Duration;
import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.attributeToBe;
import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.presenceOfElementLocated;
import static org.openqa.selenium.support.ui.ExpectedConditions.stalenessOf;
import static org.openqa.selenium.support.ui.ExpectedConditions.urlContains;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;
import static utils.plants.PlantStoreConfig.ADMIN_PASSWORD;
import static utils.plants.PlantStoreConfig.ADMIN_USER;
import static utils.plants.PlantStoreConfig.BASE_URL;

public class AdminCategoryListPage {
    private static final By CATEGORY_ROWS = By.cssSelector("#categories-body tr[data-id]");
    private static final By ID_SORT_HEADER =
            By.cssSelector("#categories-table th[data-sort='id']");
    private static final By PARENT_SORT_HEADER =
            By.cssSelector("#categories-table th[data-sort='parent'] .sort-link");
    private static final By NEXT_PAGE =
            By.cssSelector("#pagination button[aria-label='Next page']");
    private static final By ADD_CATEGORY =
            By.cssSelector("[data-testid='add-category']");
    private static final By PAGE_ALERT =
            By.cssSelector("#page-alert .alert-text");
    private static final By CONFIRM_DIALOG =
            By.cssSelector("[data-testid='confirm-dialog']");
    private static final By CONFIRM_MESSAGE =
            By.cssSelector("[data-testid='confirm-message']");
    private static final By CONFIRM_OK =
            By.cssSelector("[data-testid='confirm-ok']");
    private static final By EMPTY_RESULT =
            By.cssSelector("[data-testid='categories-empty']");
    private static final By SEARCH_BUTTON =
            By.cssSelector("[data-testid='category-search-button']");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public AdminCategoryListPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void signInAndOpenCategoryList() {
        signInAndOpenCategoryList(null);
    }

    public void signInAndOpenCategoryList(Integer pageSize) {
        signIn();

        String path = "/admin/categories";
        if (pageSize != null) {
            path += "?size=" + pageSize;
        }
        driver.get(BASE_URL + path);
        visible(By.cssSelector("#categories-table"));
        waitForListResult();
    }

    public void openAddCategoryForm() {
        signIn();
        driver.get(BASE_URL + "/admin/categories/add");
        visible(By.id("parentId"));
        wait.until(browser -> browser.findElements(By.cssSelector("#parentId option")).size() > 1);
    }

    public void openEditCategory(long id) {
        signIn();
        driver.get(BASE_URL + "/admin/categories/edit/" + id);
        visible(By.cssSelector("[data-testid='category-not-found']"));
    }

    public String categoryNotFoundMessage() {
        return visible(By.cssSelector("[data-testid='category-not-found']")).getText();
    }

    public List<String> parentCategoryOptions() {
        return new Select(visible(By.id("parentId"))).getOptions().stream()
                .map(WebElement::getText)
                .toList();
    }

    public void submitCategory(String name, String parentName) {
        submitCategoryForm(name, parentName);
        wait.until(browser ->
                URI.create(browser.getCurrentUrl()).getPath().equals("/admin/categories"));
        visible(PAGE_ALERT);
    }

    public void submitCategoryForm(String name, String parentName) {
        WebElement nameInput = visible(By.id("name"));
        nameInput.clear();
        nameInput.sendKeys(name);
        if (parentName != null) {
            new Select(visible(By.id("parentId"))).selectByVisibleText(parentName);
        }
        wait.until(elementToBeClickable(By.id("save-button"))).click();
    }

    public void editCategory(String existingName, String updatedName) {
        signInAndOpenCategoryList();
        searchCategories(existingName);
        WebElement row = driver.findElements(CATEGORY_ROWS).stream()
                .filter(categoryRow -> categoryRow.findElement(By.cssSelector(".category-name"))
                        .getText().equals(existingName))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Category " + existingName + " is not visible."));
        row.findElement(By.cssSelector("a.btn-edit")).click();
        wait.until(browser ->
                URI.create(browser.getCurrentUrl()).getPath().startsWith("/admin/categories/edit/"));

        WebElement nameInput = visible(By.id("name"));
        nameInput.clear();
        nameInput.sendKeys(updatedName);
        wait.until(elementToBeClickable(By.id("save-button"))).click();
        wait.until(browser ->
                URI.create(browser.getCurrentUrl()).getPath().equals("/admin/categories"));
        visible(PAGE_ALERT);
    }

    public String pageAlertMessage() {
        return visible(PAGE_ALERT).getText();
    }

    public String categoryNameValidationMessage() {
        return visible(By.id("name-error")).getText();
    }

    public String parentNameForCategory(String name) {
        return driver.findElements(CATEGORY_ROWS).stream()
                .filter(row -> row.findElement(By.cssSelector(".category-name")).getText().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Category " + name + " is not visible."))
                .findElement(By.cssSelector(".category-parent")).getText();
    }

    public long requestCategoryDeletion(String name) {
        signInAndOpenCategoryList();
        searchCategories(name);
        WebElement row = categoryRow(name);
        long id = Long.parseLong(row.getDomAttribute("data-id"));
        row.findElement(By.cssSelector("button.btn-delete")).click();
        visible(CONFIRM_DIALOG);
        return id;
    }

    public String deletionConfirmationMessage() {
        return visible(CONFIRM_MESSAGE).getText();
    }

    public void confirmCategoryDeletion() {
        wait.until(elementToBeClickable(CONFIRM_OK)).click();
        visible(PAGE_ALERT);
    }

    private void signIn() {
        driver.get(BASE_URL + "/admin/login");
        visible(By.id("username")).sendKeys(ADMIN_USER);
        visible(By.id("password")).sendKeys(ADMIN_PASSWORD);
        wait.until(elementToBeClickable(By.id("login-submit"))).click();
        wait.until(urlContains("/admin/dashboard"));
    }

    public int firstPageCategoryCount() {
        return driver.findElements(CATEGORY_ROWS).size();
    }

    public void searchCategories(String searchTerm) {
        WebElement previousResult = currentResultMarker();
        WebElement searchInput = visible(By.id("search"));
        searchInput.clear();
        searchInput.sendKeys(searchTerm);
        wait.until(elementToBeClickable(SEARCH_BUTTON)).click();
        wait.until(stalenessOf(previousResult));
        waitForListResult();
    }

    public void clickResetFilters() {
        WebElement previousResult = currentResultMarker();
        wait.until(elementToBeClickable(
                By.cssSelector("[data-testid='category-reset-button']"))).click();
        wait.until(stalenessOf(previousResult));
        waitForListResult();
    }

    public String searchKeyword() {
        return visible(By.id("search")).getAttribute("value");
    }

    public String parentFilterValue() {
        return visible(By.id("parentId")).getAttribute("value");
    }

    public String queryString() {
        return URI.create(driver.getCurrentUrl()).getRawQuery();
    }

    public void filterCategoriesByParent(String parentName) {
        WebElement previousResult = wait.until(presenceOfElementLocated(CATEGORY_ROWS));
        new Select(visible(By.id("parentId"))).selectByVisibleText(parentName);
        wait.until(stalenessOf(previousResult));
        waitForListResult();
    }

    public void sortByParentDescending() {
        clickParentSortHeader();
        wait.until(attributeToBe(By.cssSelector("#categories-table th[data-sort='parent']"),
                "aria-sort", "ascending"));
        clickParentSortHeader();
        wait.until(attributeToBe(By.cssSelector("#categories-table th[data-sort='parent']"),
                "aria-sort", "descending"));
    }

    public List<String> categoryNames() {
        return driver.findElements(CATEGORY_ROWS).stream()
                .map(row -> row.findElement(By.cssSelector(".category-name")).getText())
                .toList();
    }

    public String emptyMessage() {
        return visible(EMPTY_RESULT).getText();
    }

    public List<Long> firstPageCategoryIds() {
        return driver.findElements(CATEGORY_ROWS).stream()
                .map(row -> Long.parseLong(row.getAttribute("data-id")))
                .toList();
    }

    public List<CategoryRow> displayedCategories() {
        return driver.findElements(CATEGORY_ROWS).stream().map(row -> {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            String parentName = cells.get(2).getText();
            return new CategoryRow(cells.get(1).getText(),
                    parentName.equals("—") ? null : parentName);
        }).toList();
    }

    public String idSortOrder() {
        wait.until(attributeToBe(ID_SORT_HEADER, "aria-sort", "ascending"));
        return driver.findElement(ID_SORT_HEADER).getAttribute("aria-sort");
    }

    public boolean nextPageIsAvailable() {
        return wait.until(visibilityOfElementLocated(NEXT_PAGE)).isEnabled();
    }

    public boolean everyRowHasEditAndDeleteActions() {
        List<WebElement> rows = driver.findElements(CATEGORY_ROWS);
        return rows.size() == 10 && rows.stream().allMatch(row -> {
            List<WebElement> editLinks = row.findElements(By.cssSelector("a.btn-edit"));
            List<WebElement> deleteButtons = row.findElements(By.cssSelector("button.btn-delete"));
            return editLinks.size() == 1 && editLinks.get(0).isDisplayed()
                    && editLinks.get(0).getText().contains("Edit")
                    && deleteButtons.size() == 1 && deleteButtons.get(0).isDisplayed()
                    && deleteButtons.get(0).getText().contains("Delete");
        });
    }

    public boolean addCategoryButtonIsVisible() {
        return wait.until(visibilityOfElementLocated(ADD_CATEGORY)).isDisplayed();
    }

    private WebElement categoryRow(String name) {
        return driver.findElements(CATEGORY_ROWS).stream()
                .filter(row -> row.findElement(By.cssSelector(".category-name")).getText().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Category " + name + " is not visible."));
    }

    private WebElement visible(By locator) {
        return wait.until(visibilityOfElementLocated(locator));
    }

    private void waitForListResult() {
        wait.until(browser -> !browser.findElements(CATEGORY_ROWS).isEmpty()
                || !browser.findElements(EMPTY_RESULT).isEmpty());
    }

    private WebElement currentResultMarker() {
        return wait.until(browser -> {
            List<WebElement> rows = browser.findElements(CATEGORY_ROWS);
            if (!rows.isEmpty()) {
                return rows.get(0);
            }
            List<WebElement> emptyResults = browser.findElements(EMPTY_RESULT);
            return emptyResults.isEmpty() ? null : emptyResults.get(0);
        });
    }

    private void clickParentSortHeader() {
        WebElement previousResult = wait.until(presenceOfElementLocated(CATEGORY_ROWS));
        wait.until(elementToBeClickable(PARENT_SORT_HEADER)).click();
        wait.until(stalenessOf(previousResult));
        waitForListResult();
    }

    public record CategoryRow(String name, String parentName) {}
}
