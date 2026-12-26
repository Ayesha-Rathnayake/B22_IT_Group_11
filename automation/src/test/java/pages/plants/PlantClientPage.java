package pages.plants;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.time.Duration;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;
import static utils.plants.PlantStoreConfig.*;

public class PlantClientPage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    public PlantClientPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected WebElement visible(By locator) {
        return wait.until(visibilityOfElementLocated(locator));
    }

    public void open(String path) {
        driver.get(BASE_URL + path);
    }

    public String path() {
        return URI.create(driver.getCurrentUrl()).getPath();
    }

    public String title() {
        return visible(By.cssSelector("[data-testid='page-title']")).getText();
    }

    public void signIn() {
        visible(By.id("username")).sendKeys(CLIENT_USER);
        driver.findElement(By.id("password")).sendKeys(CLIENT_PASSWORD);
        wait.until(elementToBeClickable(By.id("login-submit"))).click();
    }

    public String signedInUser() {
        return visible(By.cssSelector("[data-testid='header-username']")).getText();
    }
}
