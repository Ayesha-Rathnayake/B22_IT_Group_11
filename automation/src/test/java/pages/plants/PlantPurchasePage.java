package pages.plants;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.urlToBe;
import static utils.plants.PlantStoreConfig.BASE_URL;

public class PlantPurchasePage extends PlantClientPage {
    public PlantPurchasePage(WebDriver driver) {
        super(driver);
    }

    public String name() {
        return visible(By.cssSelector("#buy-card #plant-name")).getText();
    }

    public String availableStock() {
        return visible(By.id("available-stock")).getText();
    }

    public void confirm(int quantity) {
        WebElement input = visible(By.id("quantity"));
        input.clear();
        input.sendKeys(String.valueOf(quantity));
        wait.until(elementToBeClickable(By.id("confirm-purchase"))).click();
        wait.until(urlToBe(BASE_URL + "/client/purchases"));
    }

    public String outOfStockMessage() {
        return visible(By.id("out-of-stock")).getText();
    }

    public boolean canConfirm() {
        return visible(By.id("confirm-purchase")).isEnabled();
    }

    private WebElement purchaseLink(int id) {
        return visible(By.cssSelector("#purchases-body .plant-link[href='/client/plants/" + id + "']"));
    }

    public String purchaseQuantity(int id) {
        return purchaseLink(id).findElement(By.xpath("ancestor::tr")).findElement(By.cssSelector(".purchase-quantity"))
                .getText();
    }

    public void openPurchasedPlant(int id) {
        purchaseLink(id).click();
    }
}
