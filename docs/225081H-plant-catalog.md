# Plant Catalog and Plant Details · 225081H

**33 of 33 manual cases automated.** The isolated run on 26 December 2026 passed 30 cases (90.9%) and failed 3 (9.1%). No cases were skipped or blocked. The three failures reproduce two stock problems. All 15 REST Assured API cases passed.

## Find a test

All [225081H features](../automation/src/test/resources/features/225081H/) are grouped by topic. Use the [case register](#case-register) to jump directly to a manual ID.

| Topic | Cases | Cucumber tag | Features | Java steps |
| --- | ---: | --- | --- | --- |
| Plant Catalog | 22 | `@plantCatalog` | [UI](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalog.feature) · [API](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalogAPI.feature) | [Catalog](../automation/src/test/java/stepdefinitions/plants/catalog/PlantCatalogSteps.java) |
| Plant Details | 8 | `@plantDetails` | [UI](../automation/src/test/resources/features/225081H/plant-details/PlantDetails.feature) · [API](../automation/src/test/resources/features/225081H/plant-details/PlantDetailsAPI.feature) | [Details](../automation/src/test/java/stepdefinitions/plants/details/PlantDetailsSteps.java) |
| Plant Stock | 3 | `@plantStock` | [Stock and purchase](../automation/src/test/resources/features/225081H/plant-stock/PlantStock.feature) | [Stock](../automation/src/test/java/stepdefinitions/plants/stock/PlantStockSteps.java) |

Use `@225081H` for all three folders. They share [UI steps](../automation/src/test/java/stepdefinitions/plants/PlantUiSteps.java), [API steps](../automation/src/test/java/stepdefinitions/plants/PlantApiSteps.java) and [configuration](../automation/src/test/java/utils/plants/PlantStoreConfig.java). After switching from the old package layout, run `mvn clean test-compile` in `automation/` to clear stale compiled steps. Save any reports you need first.

## Run all 33 cases

From the repository root, point the [runner](../automation/run-plant-catalog.sh) at the supplied training JAR. Use the build that includes the browser UI. This requires Bash, Java 21, Maven, Chrome, MySQL (`mysqld` and `mysql`), curl and OpenSSL. Selenium Manager resolves ChromeDriver on the first run.

```sh
./automation/run-plant-catalog.sh "/path/to/qa-training-app.jar"
```

Set `MVN` to the absolute path of the Maven executable if `mvn` is outside your PATH. The script starts a temporary MySQL instance on loopback port 33891 (override with `CATALOG_DB_PORT`) and runs the app on a separate, automatically assigned port. It loads the [15-plant dataset](../automation/src/test/resources/testdata/225081H/plant-catalog.sql) after the app creates its tables, then starts Cucumber. It shuts down both temporary processes and removes their data even if Maven reports failures. The instance on port 8080 can stay running.

Maven reports **BUILD FAILURE** when a stock assertion fails. Open `automation/target/cucumber-reports/cucumber.html` for steps, observed values and screenshots. The same directory contains `cucumber.json` and JUnit `cucumber.xml`. Maven writes summaries to `automation/target/surefire-reports/`. Copy any reports you need before the next run.

## Check a result

Open `automation/target/cucumber-reports/cucumber.html` in a browser. Search the report for a case tag such as `@PC-API-009`, expand the scenario and check each step. A red step shows the failed assertion. UI failures include a screenshot. The [Excel results](../evidence/225081H/Plant-Test-Results-225081H.xlsx) use columns G and H for Actual Result and Status. The first 30 cases are on Template and the three stock cases are on Update.

The API scenarios use a shared Given step to initialize [PlantApiClient](../automation/src/test/java/api/plants/PlantApiClient.java). The [API steps](../automation/src/test/java/stepdefinitions/plants/PlantApiSteps.java) submit requests through REST Assured and check the HTTP status and response fields. Authenticated scenarios check the returned role and token. Guest requests omit authentication.

The QA lead's category example is separate. To reproduce it, set `CATEGORY_API_BASE_URL`, `CATEGORY_ADMIN_USERNAME` and `CATEGORY_ADMIN_PASSWORD` in your environment and run `mvn test "-Dcucumber.filter.tags=@CAT-API-016"` from `automation/`. Save the plant report first because the runner reuses the report path.

## Run against an existing test server

The default URL is `http://localhost:8080`. Use `-Dqa.baseUrl=http://localhost:9090` or `QA_BASE_URL` to change it. Chrome runs headless by default. Use `-Dheadless=false` to watch. Login uses the supplied training accounts, with overrides through `QA_CLIENT_USER`, `QA_CLIENT_PASSWORD`, `QA_ADMIN_USER` and `QA_ADMIN_PASSWORD`.

The existing catalog on port 8080 held 23 plants, including Boston Fern at ID 1. These nine checks passed there without creating inventory or purchases. They assume plant 1 exists, ID 999999 is absent and the two negative search inputs have no matches.

```sh
cd automation
mvn test "-Dcucumber.filter.tags=@225081H and not @seeded and not @writes"
```

For an existing **disposable** server with the 15-plant dataset, select cases by topic, layer or original ID. The last command creates a sale.

```sh
mvn test "-Dcucumber.filter.tags=@225081H and @plantCatalog"
mvn test "-Dcucumber.filter.tags=@225081H and @plantDetails"
mvn test "-Dcucumber.filter.tags=@225081H and @api and not @writes"
mvn test "-Dcucumber.filter.tags=@225081H and @ui and not @writes"
mvn test "-Dcucumber.filter.tags=@PC-UI-012"
mvn test "-Dcucumber.filter.tags=@PC-UI/API-31"
```

- `@seeded` marks checks that depend on particular names, IDs, categories, prices or totals. The supplied register names 13 plants. Boston Fern and Maidenhair Fern complete the six Ferns. The SQL supplies example values where the register leaves other fields open. Only import it into a fresh test schema with empty category and plant tables.
- `@writes` marks the three additional stock cases. REST Assured creates a uniquely named plant and categories, then verifies the starting quantity. Unsold records are removed after the scenario. A sale prevents deletion of its plant, so use a fresh database before repeating the seeded suite. An unfiltered `mvn test` includes writes.
- PC-UI/API-31 uses Apple Tree, matching the steps and test data. The precondition also mentions Rose. The two Rose scenarios use separate plants at quantities 0 and 5.
- The [JUnit runner](../automation/src/test/java/runners/CucumberTestRunner.java) loads the [step definitions](../automation/src/test/java/stepdefinitions/plants/), [browser hooks](../automation/src/test/java/hooks/plants/PlantBrowser.java), [page objects](../automation/src/test/java/pages/plants/) and [REST Assured helpers](../automation/src/test/java/api/plants/). Each UI scenario gets a fresh Chrome session.

## Stock findings

**PC-UI/API-31 · BUG-PC-001** — Apple Tree WZINPIBQ (ID 18) started with one unit. The client bought one and [My Purchases recorded one](../evidence/225081H/PC-UI-API-31-receipt.png). The admin API still returned quantity 1. Both [details](../evidence/225081H/PC-UI-API-31-details.png) and the [refreshed catalog](../evidence/225081H/PC-UI-API-31-catalog.png) showed “Only 1 left” with Buy enabled. Expected quantity 0, a red “Out of Stock” badge and disabled Buy. The test did not submit a second purchase.

**PC-UI-011 and PC-UI-32** — The catalog showed green “In Stock” and enabled Buy for two plants with zero units. The details API correctly returned `OUT_OF_STOCK` for Bonsai Tree (ID 3), yet Buy opened [its checkout page](../evidence/225081H/PC-UI-011-checkout.png). For Rose AIBDGHHE (ID 16), compare the [catalog card](../evidence/225081H/PC-UI-32-catalog.png) with [checkout](../evidence/225081H/PC-UI-32-checkout.png), which showed zero available and disabled Confirm Purchase. The catalog should show red “Out of Stock” and disable Buy.

**PC-UI-33** — Rose TTKAKLVC (ID 17) had exactly five units. The badge was green and read “In Stock” without displaying the count. Buy was enabled.

## Case register

Owner **225081H**. Each link opens the corresponding Gherkin case. Priorities are proposed for regression planning. Manual results were supplied only for the final three cases. All results below come from the isolated run, counting the combined UI/API case once.

| Manual ID | Layer | Check | Priority | Automated result |
| --- | --- | --- | --- | --- |
| [PC-UI-001](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalog.feature#L4) | UI | Guest redirect from /client | High | Pass |
| [PC-UI-002](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalog.feature#L9) | UI | First 12 plants in name order | High | Pass |
| [PC-UI-003](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalog.feature#L14) | UI | Three remaining plants on page 2 | Medium | Pass |
| [PC-UI-004](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalog.feature#L21) | UI | Case-insensitive partial search | High | Pass |
| [PC-UI-005](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalog.feature#L27) | UI | Exact empty search message | Medium | Pass |
| [PC-UI-006](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalog.feature#L33) | UI | Indoor includes both subcategories | Medium | Pass |
| [PC-UI-007](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalog.feature#L42) | UI | Succulents only | Medium | Pass |
| [PC-UI-008](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalog.feature#L50) | UI | Descending prices and two decimals | Medium | Pass |
| [PC-UI-009](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalog.feature#L59) | UI | Monstera hides the count | High | Pass |
| [PC-UI-010](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalog.feature#L64) | UI | Fiddle Leaf Fig displays three left | High | Pass |
| [PC-UI-011](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalog.feature#L69) | UI | Bonsai Tree at zero blocks Buy | High | Fail |
| [PC-UI-012](../automation/src/test/resources/features/225081H/plant-details/PlantDetails.feature#L4) | UI | Aloe Vera details, category path and price | High | Pass |
| [PC-UI-013](../automation/src/test/resources/features/225081H/plant-details/PlantDetails.feature#L12) | UI | Back to Catalog link | Medium | Pass |
| [PC-UI-014](../automation/src/test/resources/features/225081H/plant-details/PlantDetails.feature#L19) | UI | Return to Buy after login | High | Pass |
| [PC-UI-015](../automation/src/test/resources/features/225081H/plant-details/PlantDetails.feature#L27) | UI | Unknown plant message | Medium | Pass |
| [PC-API-001](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalogAPI.feature#L7) | API | Default pagination and name order | High | Pass |
| [PC-API-002](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalogAPI.feature#L14) | API | Ordered category hierarchy | Medium | Pass |
| [PC-API-003](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalogAPI.feature#L22) | API | Mixed-case partial search | High | Pass |
| [PC-API-004](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalogAPI.feature#L30) | API | Literal percent and underscore | Medium | Pass |
| [PC-API-005](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalogAPI.feature#L37) | API | Indoor category filter | Medium | Pass |
| [PC-API-006](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalogAPI.feature#L47) | API | Succulents category filter | Medium | Pass |
| [PC-API-007](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalogAPI.feature#L55) | API | Descending price and ID tie-breaker | Medium | Pass |
| [PC-API-008](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalogAPI.feature#L66) | API | Page beyond the last page | Medium | Pass |
| [PC-API-009](../automation/src/test/resources/features/225081H/plant-details/PlantDetailsAPI.feature#L14) | API | Client sees hidden quantity at ten | High | Pass |
| [PC-API-010](../automation/src/test/resources/features/225081H/plant-details/PlantDetailsAPI.feature#L19) | API | Guest sees three remaining units | High | Pass |
| [PC-API-011](../automation/src/test/resources/features/225081H/plant-details/PlantDetailsAPI.feature#L24) | API | Admin sees out-of-stock details | High | Pass |
| [PC-API-012](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalogAPI.feature#L75) | API | Invalid token on the public catalog | Medium | Pass |
| [PC-API-013](../automation/src/test/resources/features/225081H/plant-details/PlantDetailsAPI.feature#L29) | API | Missing plant returns 404 | Medium | Pass |
| [PC-API-014](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalogAPI.feature#L80) | API | Page size 101 returns 400 | Medium | Pass |
| [PC-API-015](../automation/src/test/resources/features/225081H/plant-catalog/PlantCatalogAPI.feature#L87) | API | Unsupported POST returns 405 | Medium | Pass |
| [PC-UI/API-31](../automation/src/test/resources/features/225081H/plant-stock/PlantStock.feature#L18) | UI + API | Last-unit purchase and stock reduction (BUG-PC-001) | Critical | Fail |
| [PC-UI-32](../automation/src/test/resources/features/225081H/plant-stock/PlantStock.feature#L4) | UI | Zero-stock Rose blocks Buy | High | Fail |
| [PC-UI-33](../automation/src/test/resources/features/225081H/plant-stock/PlantStock.feature#L11) | UI | Green badge at exactly five units | High | Pass |

### Execution environment

26 December 2026, 11:04 Asia/Colombo · macOS arm64 · JDK 21.0.9 · Maven 3.9.11 · Chrome 159.0.8154.113 · MySQL 9.7.1 · Cucumber 7.20.1 · Selenium 4.27.0 · REST Assured 5.5.0.

Training JAR SHA-256 `3827a86a5b5daf03c43dfd9242aa177d6270783fe49e1f30f6035f32dc1212de`. Screenshots show the local training account and generated plants. The app, its configuration and database are external to this repository.
