package hooks.admin;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AdminUiBrowser {

    private static final ThreadLocal<ChromeDriver> BROWSER =
            new ThreadLocal<>();

    private static final Path EVIDENCE_DIRECTORY =
            Path.of("..", "evidence", "224140G", "ui");

    private static final Pattern TEST_CASE_PATTERN =
            Pattern.compile("(UM|AD)-UI-\\d+");


    // =====================================================
    // INITIALIZE BROWSER
    // =====================================================

    @Before("@224140G and @ui")
    public void start() {

        ChromeOptions options = new ChromeOptions()
                .addArguments("--window-size=1440,1050");

        if (Boolean.parseBoolean(
                System.getProperty("headless", "true"))) {

            options.addArguments("--headless=new");
        }

        BROWSER.set(new ChromeDriver(options));
    }


    // =====================================================
    // RETRIEVE CURRENT BROWSER
    // =====================================================

    public static ChromeDriver driver() {

        return BROWSER.get();
    }


    // =====================================================
    // CAPTURE SCREENSHOT EVIDENCE
    // =====================================================

    private void saveScreenshot(
            ChromeDriver driver,
            Scenario scenario) throws IOException {

        Matcher matcher = TEST_CASE_PATTERN.matcher(
                scenario.getName()
        );

        String testCaseId = matcher.find()
                ? matcher.group()
                : scenario.getName()
                .replaceAll("[^a-zA-Z0-9-]", "_");

        String result = scenario.getStatus().name();

        if ("PASSED".equals(result)) {
            result = "PASS";
        } else if ("FAILED".equals(result)) {
            result = "FAIL";
        }

        String fileName =
                testCaseId + "_" + result + ".png";

        Files.createDirectories(EVIDENCE_DIRECTORY);

        byte[] screenshot =
                driver.getScreenshotAs(OutputType.BYTES);

        Path screenshotPath =
                EVIDENCE_DIRECTORY.resolve(fileName);

        Files.write(screenshotPath, screenshot);

        scenario.attach(
                screenshot,
                "image/png",
                testCaseId + " - " + result
        );

        System.out.println(
                "Screenshot saved: "
                        + screenshotPath.toAbsolutePath()
        );
    }


    // =====================================================
    // SAVE EVIDENCE AND CLOSE BROWSER
    // =====================================================

    @After(value = "@224140G and @ui", order = 0)
    public void finish(Scenario scenario)
            throws IOException {

        ChromeDriver driver = driver();

        if (driver == null) {
            return;
        }

        try {

            saveScreenshot(driver, scenario);

        } finally {

            try {

                driver.quit();

            } finally {

                BROWSER.remove();
            }
        }
    }
}