package hooks.categories;

import hooks.plants.PlantBrowser;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.chrome.ChromeDriver;
import pages.categories.AdminCategoryListPage;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class CategoryUiEvidenceHook {
    private static final String RESET_CASE_TAG = "@CAT-UI-31";
    private static final String SEARCH_KEYWORD = "Indoor";
    private static final String EVIDENCE_FILE_STEM =
            "CAT-UI-31-reset-keyword-remains-after-reset";
    private static final Path EVIDENCE_DIRECTORY =
            Path.of("evidence", "225047K", "defects");

    @After(value = RESET_CASE_TAG, order = 20000)
    public void saveResetDefectScreenshot(Scenario scenario) throws IOException {
        if (!scenario.isFailed()) {
            return;
        }

        ChromeDriver driver = PlantBrowser.driver();
        if (driver == null) {
            scenario.log("Reset defect screenshot was not captured because the browser is unavailable.");
            return;
        }

        AdminCategoryListPage categoryList = new AdminCategoryListPage(driver);
        if (!SEARCH_KEYWORD.equals(categoryList.searchKeyword())
                || categoryList.queryString() != null) {
            scenario.log("Reset defect screenshot was not saved because the observed state "
                    + "did not confirm the retained search keyword after Reset.");
            return;
        }

        byte[] screenshot = driver.getScreenshotAs(OutputType.BYTES);
        Path repositoryRoot = repositoryRoot();
        Path evidenceDirectory = repositoryRoot.resolve(EVIDENCE_DIRECTORY);
        Files.createDirectories(evidenceDirectory);

        Path screenshotPath = saveWithoutOverwrite(evidenceDirectory, screenshot);
        scenario.log("Saved confirmed Reset defect screenshot: "
                + repositoryRoot.relativize(screenshotPath).toString().replace('\\', '/'));
    }

    private Path saveWithoutOverwrite(Path directory, byte[] screenshot) throws IOException {
        for (int suffix = 0; ; suffix++) {
            String fileName = EVIDENCE_FILE_STEM
                    + (suffix == 0 ? "" : "-" + suffix) + ".png";
            Path candidate = directory.resolve(fileName);
            try {
                return Files.write(candidate, screenshot,
                        StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            } catch (FileAlreadyExistsException alreadyExists) {
                // Preserve earlier run evidence and try a collision suffix.
            }
        }
    }

    private Path repositoryRoot() {
        Path candidate = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        while (candidate != null) {
            if (Files.isDirectory(candidate.resolve("automation"))
                    && Files.isDirectory(candidate.resolve("evidence"))) {
                return candidate;
            }
            candidate = candidate.getParent();
        }
        throw new IllegalStateException("Could not locate the repository root for Category evidence.");
    }
}
