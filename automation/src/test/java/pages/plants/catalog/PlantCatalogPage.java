package pages.plants.catalog;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;
import pages.plants.PlantClientPage;
import pages.plants.PlantStock;

import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.stalenessOf;

public class PlantCatalogPage extends PlantClientPage {
    private static final By CARD = By.cssSelector("#plant-grid .plant-card");
    private static final By EMPTY = By.cssSelector("[data-testid='catalog-empty']");
    private static final By RESULT = By.cssSelector("#plant-grid .plant-card, [data-testid='catalog-empty']");
    private static final By NAME = By.cssSelector(".plant-name");
    private static final By BUY = By.cssSelector(".btn-buy");

    public PlantCatalogPage(WebDriver driver) {
        super(driver);
    }

    public void awaitResults() {
        visible(RESULT);
    }

    // The filter and pagination controls replace the grid asynchronously on the same page.
    private void update(Runnable action) {
        WebElement previous = visible(RESULT);
        action.run();
        wait.until(stalenessOf(previous));
        awaitResults();
    }

    public void search(String term) {
        WebElement search = visible(By.id("search"));
        search.clear();
        search.sendKeys(term);
        update(() -> driver.findElement(By.cssSelector("[data-testid='catalog-search-button']")).click());
    }

    public void filterBy(String category) {
        update(() -> new Select(driver.findElement(By.id("categoryId"))).selectByVisibleText(category));
    }

    public void sortByDescendingPrice() {
        update(() -> new Select(driver.findElement(By.id("sort"))).selectByValue("price-desc"));
    }

    public void selectPage(int page) {
        WebElement button = visible(By.cssSelector("#pagination [aria-label='Page " + page + "']"));
        new Actions(driver).scrollToElement(button).perform();
        update(button::click);
    }

    public String currentPage() {
        return visible(By.cssSelector("#pagination [aria-current='page']")).getText();
    }

    public String emptyMessage() {
        return visible(EMPTY).getText();
    }

    public List<String> names() {
        return driver.findElements(CARD).stream().map(card -> card.findElement(NAME).getText()).toList();
    }

    public List<String> categories() {
        return texts(".plant-category");
    }

    public List<String> prices() {
        return texts(".plant-price");
    }

    private List<String> texts(String selector) {
        return driver.findElements(CARD).stream()
                .map(card -> card.findElement(By.cssSelector(selector)).getText()).toList();
    }

    private WebElement card(String name) {
        return driver.findElements(CARD).stream()
                .filter(card -> name.equals(card.findElement(NAME).getText()))
                .findFirst().orElseThrow(() -> new AssertionError("Missing card for " + name + " among " + names()));
    }

    public PlantStock stock(String name) {
        WebElement card = card(name);
        return PlantStock.read(card.findElement(By.cssSelector(".stock-badge")), card.findElement(BUY));
    }

    public void openDetails(String name) {
        card(name).findElement(NAME).click();
    }

    public void clickBuy(String name) {
        card(name).findElement(BUY).click();
    }

    public void refresh() {
        driver.navigate().refresh();
        awaitResults();
    }
}
