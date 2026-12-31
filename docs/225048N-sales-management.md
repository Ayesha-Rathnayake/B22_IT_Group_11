# 225048N — Admin Sales Management automation

**Group:** B22 IT Group 11  
**Framework:** Java 21, Maven, Cucumber 7.20.1, Selenium 4.27.0, REST Assured 5.5.0, JUnit 4.13.2 (the existing develop branch versions).  
**Sources:** TestCaseDocument__GroupNumber__v0.1.xlsx (Template and Update sheets); QA Training App SRS v2.2, especially sections 2.1, 2.4–2.5, 4.2–4.9 and 6.5; group develop branch.

## Coverage

- API: SM-API-001 through SM-API-017 (17 case IDs, 19 executed scenarios because SM-API-016 has three date combinations).
- UI: SM-UI-001 through SM-UI-016, plus AD-UI-017 (17 case IDs).
- Total: 34 manual case IDs / 36 concrete Cucumber scenarios.
- All scenarios use the member tag `@225048N`, plus `@api` or `@ui` and the original case ID.
- See [coverage matrix](225048N-automation-coverage.csv). Its automation result is NOT RUN; the manual result is historical, not a new result.

## Files to add to the shared repository

```
automation/src/test/
├── java/
│   ├── api/sales/SalesApiClient.java
│   ├── api/sales/SalesFixture.java
│   ├── hooks/sales/SalesBrowser.java
│   ├── pages/sales/AdminSalesPage.java
│   └── stepdefinitions/sales/
│       ├── SalesApiSteps.java
│       └── SalesUiSteps.java
└── resources/features/225048N/sales-management/
    ├── SalesManagementAPI.feature
    ├── SalesManagementUI.feature
    └── AdminHeaderUI.feature
docs/
├── 225048N-sales-management.md
└── 225048N-automation-coverage.csv
```

Reuse the existing `automation/pom.xml`, `runners.CucumberTestRunner`, `utils.plants.PlantStoreConfig`, `api.plants.PlantApiClient` and `pages.plants.management.AdminPlantPage`. No changes to teammates' source files, shared runner, pom or configuration are needed. This additive layout follows the 225094B and 225081H suites on develop.

## 1. Set up the feature branch

If you do not already have a local clone:

```powershell
git clone https://github.com/Ayesha-Rathnayake/B22_IT_Group_11.git
cd B22_IT_Group_11
```

If already cloned, open the repository folder. Commit or stash any unrelated local changes first.

```powershell
git fetch origin
git switch develop
git pull --ff-only origin develop
git switch -c feature/sales-management-225048N
```

Extract the supplied ZIP into the root of that repository, preserving the `automation/` and `docs/` folders. This is a file overlay, not a new Maven project. If a feature branch or one of the supplied files already exists, inspect it before replacing anything.

## 2. Start the isolated QA app

- Install JDK 21, Maven, Chrome and Git. Verify `java -version` and `mvn -version`.
- Start the supplied QA Training App JAR with the assignment's application configuration and your own local test database (see the deployment guide).
- Check http://localhost:8080/api/health, http://localhost:8080/admin/login and http://localhost:8080/swagger-ui.html.
- Confirm Swagger request/response shapes for the sales endpoints and the client purchase fixture endpoint.
- Confirm the Admin Sales page's HTML locators against `AdminSalesPage.java`. Login and common UI patterns use the teammate's existing page object; sales-specific selectors have not yet been verified on the running app.
- The suite uses the shared PlantStoreConfig default URL and training users; override with QA_BASE_URL, QA_ADMIN_USER, QA_ADMIN_PASSWORD, QA_CLIENT_USER and QA_CLIENT_PASSWORD if required. Do not commit private credentials.

## 3. Dry run then execute

From repository root, first check Cucumber discovery and binding (this still requires Maven and dependencies, but does not start the browser or API):

```powershell
mvn -f automation/pom.xml test "-Dcucumber.filter.tags=@225048N" "-Dcucumber.execution.dry-run=true"
```

Run only scenarios which require no temporary writes, including the leap-day API regression and Admin header:

```powershell
mvn -f automation/pom.xml test "-Dcucumber.filter.tags=@225048N and not @writes"
```

Run all API scenarios against the isolated local database:

```powershell
mvn -f automation/pom.xml test "-Dcucumber.filter.tags=@225048N and @api" "-Dqa.sales.allowWrites=true"
```

Run all UI scenarios (visible Chrome for debugging):

```powershell
mvn -f automation/pom.xml test "-Dcucumber.filter.tags=@225048N and @ui" "-Dqa.sales.allowWrites=true" "-Dheadless=false"
```

Run one case:

```powershell
mvn -f automation/pom.xml test "-Dcucumber.filter.tags=@SM-API-001" "-Dqa.sales.allowWrites=true"
```

Run all 34 IDs (36 scenarios):

```powershell
mvn -f automation/pom.xml test "-Dcucumber.filter.tags=@225048N" "-Dqa.sales.allowWrites=true"
```

Run once with all IDs for a complete combined report. The existing runner writes HTML, JSON and JUnit XML under `automation/target/cucumber-reports/`; each new run overwrites those report paths. Copy the reports before another run if separate API and UI evidence is required.

## 4. Test data and cleanup

- For tests needing a plant, create a unique main category, subcategory and plant through REST Assured. The display name uses a short random suffix (e.g. Aloe Vera abc12345); unit price 25.00 and required stock are preserved from the workbook.
- Successful UI sales are performed with Selenium, not REST Assured. REST Assured is used to establish preconditions and verify inventory/cleanup. Scenarios do not rely on a previous scenario running.
- Case 013 API and cases 012–013 UI deliberately seed both an Admin sale and Client purchase. The Client account must be active.
- Case 008 API confirms that plant ID 99999 does not exist before testing it.
- The fixture only deletes sales associated with its unique plant ID/name and then removes the fixture plant and categories. The write tests require explicit opt-in and localhost; do not use a shared database, even for the non-fixture tag filter if it contains data other groups are changing.
- If cleanup fails (for example because a defect prevented the API from returning the created sale), inspect the local database for the fixture suffix printed by the failure. Do not delete unrelated records. Prefer resetting the isolated database to its initial state before running again.
- Tests SM-UI-012, SM-API-013 expect no unrelated plant names containing ADMIN and the username from the training account does not itself contain ADMIN. SM-UI-016 expects no actual sales on 2024-02-29. These are conditions from the manual dataset; use isolated test data.
- Browser screenshots are attached to the Cucumber report; API responses are logged with status, not the authentication token.

## 5. Known defects and workbook differences

| ID | Expected assertion in automation | Historical observation |
|---|---|---|
| SM-API-016 | All three valid 29 Feb 2024 requests return 200 | Workbook recorded 500 Unexpected server error |
| SM-UI-016 | No sales found; no server error | Workbook recorded Unexpected server error |
| AD-UI-017 | QA Training App · Admin | Workbook recorded QA Traning App · Admin |
| SM-API-008 | 404, Plant not found (original manual expected result) | Workbook recorded 400 Validation failed / errors.plantId = Plant not found, but marked Pass. Clarify which contract to use before changing this assertion. |
| SM-UI-011 | Column Plant (SRS section 6.5.1) | Workbook describes Plant name, actual is Plant; SRS supports actual label. |
| SM-UI-013 | Non-empty list of Client purchases, no Admin rows | Historical result recorded no rows; suite seeds Client purchases so it can test actual filtering. |
| SM-UI-014 | "Sold to" must be on or after "Sold from" | Workbook expected API-oriented message but observed the SRS-specified UI text. |

A defect regression must assert the correct required behavior. Do not set the expected value to 500 or the misspelled heading to make the tests green. Record actual results and create defect evidence after execution.

## 6. Validate and submit

Open the Cucumber HTML report. Verify the 34 original case IDs, 36 executed scenarios, and any genuine failures. If a step is undefined/ambiguous or Selenium cannot locate a field, fix automation first and rerun. If the assertion fails because the actual application differs from SRS, retain the required expected result and document the defect.

Update the group's test-case workbook/coverage matrix with the real results and evidence references. Do not mark an unexecuted test as Pass. Take screenshots of defects/reports and place only requested evidence under an appropriate `evidence/225048N/` folder (check team rules).

```powershell
git status
git add automation/src/test/java/api/sales automation/src/test/java/hooks/sales automation/src/test/java/pages/sales automation/src/test/java/stepdefinitions/sales automation/src/test/resources/features/225048N docs/225048N-sales-management.md docs/225048N-automation-coverage.csv
git commit -m "Add Sales Management API and UI automation for 225048N"
git push -u origin feature/sales-management-225048N
```

Create a pull request on GitHub with **base = develop**, **compare = feature/sales-management-225048N**. Review the diff and avoid committing generated targets, real credentials or other members' files.

## Final Verification Results

Execution date: 31 December 2026

| Test Suite | Executed | Passed | Failed | Errors |
|---|---:|---:|---:|---:|
| API | 19 | 15 | 4 | 0 |
| UI | 17 | 15 | 2 | 0 |
| Total | 36 | 30 | 6 | 0 |

Overall scenario pass rate: 83.33%.

All 34 assigned test case IDs were automated.
All 36 executable scenarios were run successfully
without automation execution errors.

Remaining failed assertions:
- SM-API-008: Expected HTTP 404, received HTTP 400.
  API response discrepancy requiring clarification.
- SM-API-016: Three leap-year date combinations
  returned HTTP 500 instead of HTTP 200.
- SM-UI-016: Leap-year date filtering displayed
  an unexpected server error.
- AD-UI-017: Application name was misspelled.

The expected assertions were retained to identify
application defects.

## Test Evidence

- [API report](../evidence/225048N/api-run/cucumber.html)
- [Final UI report](../evidence/225048N/ui-final/cucumber.html)
