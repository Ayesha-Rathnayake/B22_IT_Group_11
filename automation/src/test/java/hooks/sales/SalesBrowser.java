package hooks.sales;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/** Browser lifecycle is restricted to this member's UI scenarios. */
public final class SalesBrowser {
    private static final ThreadLocal<ChromeDriver> BROWSER = new ThreadLocal<>();

    @Before("@225048N and @ui")
    public void start() {
        ChromeOptions options = new ChromeOptions().addArguments("--window-size=1440,1050");
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) options.addArguments("--headless=new");
        BROWSER.set(new ChromeDriver(options));
    }

    public static ChromeDriver driver() {
        return BROWSER.get();
    }

    @After(value = "@225048N and @ui", order = 0)
    public void finish(Scenario scenario) {
        ChromeDriver driver = driver();
        if (driver == null) return;
        try {
            scenario.attach(driver.getScreenshotAs(OutputType.BYTES), "image/png",
                    scenario.isFailed() ? "Failure screenshot" : "Final UI screenshot");
        } finally {
            try {
                driver.quit();
            } finally {
                BROWSER.remove();
            }
        }
    }
}
