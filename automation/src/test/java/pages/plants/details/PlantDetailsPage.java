package pages.plants.details;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import pages.plants.PlantClientPage;
import pages.plants.PlantStock;

public class PlantDetailsPage extends PlantClientPage {
    public PlantDetailsPage(WebDriver driver) {
        super(driver);
    }

    public void openPlant(int id) {
        open("/client/plants/" + id);
    }

    public String name() {
        return visible(By.id("plant-name")).getText();
    }

    public String category() {
        return visible(By.id("plant-category")).getText();
    }

    public String price() {
        return visible(By.id("plant-price")).getText();
    }

    public PlantStock stock() {
        return PlantStock.read(visible(By.id("stock-badge")), visible(By.id("buy-button")));
    }

    public void clickBuy() {
        visible(By.id("buy-button")).click();
    }

    public String backLink() {
        return visible(By.id("back-to-catalog")).getText();
    }

    public void backToCatalog() {
        visible(By.id("back-to-catalog")).click();
    }

    public String missingMessage() {
        return visible(By.cssSelector("[data-testid='not-found-message']")).getText();
    }
}
