package hooks.plants.management;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class AdminPlantBrowser {

    private static final ThreadLocal<ChromeDriver> BROWSER =
            new ThreadLocal<>();

    @Before("@225094B and @ui")
    public void start() {

        ChromeOptions options = new ChromeOptions()
                .addArguments("--window-size=1440,1050");

        if (Boolean.parseBoolean(
                System.getProperty("headless", "true"))) {

            options.addArguments("--headless=new");
        }

        BROWSER.set(new ChromeDriver(options));
    }

    public static ChromeDriver driver() {

        return BROWSER.get();
    }

    @After(value = "@225094B and @ui", order = 0)
    public void finish(Scenario scenario) {

        ChromeDriver driver = driver();

        if (driver == null) {
            return;
        }

        try {

            if (scenario.isFailed()) {

                scenario.attach(
                        driver.getScreenshotAs(OutputType.BYTES),
                        "image/png",
                        "Failure screenshot"
                );
            }

        } finally {

            try {

                driver.quit();

            } finally {

                BROWSER.remove();
            }
        }
    }
}