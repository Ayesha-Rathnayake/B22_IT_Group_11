# Category Management · 225047K

**33 of 33 Category scenarios are automated:** 17 UI cases and 16 API cases. The previously recorded results were 32 Pass and one Fail. The latest isolated run on 27 December 2026 also passed all 16 API cases and 16 of 17 UI cases. CAT-UI-31 reproduced the Reset defect.

## Find a test

The UI cases are in the [Category Management feature](../automation/src/test/resources/features/ui/category-management.feature) and [parent display feature](../automation/src/test/resources/features/ui/category-parent.feature). The API cases are in the [Category Management API feature](../automation/src/test/resources/features/api/category-management.feature). Use the [case register](#case-register) to find a case by ID.

| Layer | Cases | Feature files | Java steps and helpers |
| --- | ---: | --- | --- |
| UI | 17 | [Category Management](../automation/src/test/resources/features/ui/category-management.feature) · [Parent display](../automation/src/test/resources/features/ui/category-parent.feature) | [CategoryUiSteps](../automation/src/test/java/stepdefinitions/categories/CategoryUiSteps.java) · [AdminCategoryListPage](../automation/src/test/java/pages/categories/AdminCategoryListPage.java) |
| API | 16 | [Category Management API](../automation/src/test/resources/features/api/category-management.feature) | [CategoryApiSteps](../automation/src/test/java/stepdefinitions/CategoryApiSteps.java) · [CategoryApiClient](../automation/src/test/java/api/CategoryApiClient.java) |

The UI scenarios reuse the [PlantBrowser hook](../automation/src/test/java/hooks/plants/PlantBrowser.java) and both layers use [PlantStoreConfig](../automation/src/test/java/utils/plants/PlantStoreConfig.java) for default URL and credentials. `CategoryApiClient` supports `CATEGORY_API_BASE_URL`, `CATEGORY_ADMIN_USERNAME` and `CATEGORY_ADMIN_PASSWORD` overrides; when unset, it uses the shared configuration.

## Run the UI cases

From the repository root, run the Category UI scenarios by their existing tags:

```powershell
mvn -f automation/pom.xml test "-Dcucumber.filter.tags=@CAT-UI-001 or @CAT-UI-002 or @CAT-UI-003 or @CAT-UI-004 or @CAT-UI-005 or @CAT-UI-006 or @CAT-UI-007 or @CAT-UI-008 or @CAT-UI-009 or @CAT-UI-010 or @CAT-UI-011 or @CAT-UI-012 or @CAT-UI-013 or @CAT-UI-014 or @CAT-UI-015 or @CAT-UI-31 or @CAT-UI-32"
```

For one case, replace the tag expression with a single tag, for example:

```powershell
mvn -f automation/pom.xml test "-Dcucumber.filter.tags=@CAT-UI-31"
```

The default base URL is `http://localhost:8080`. Set `QA_BASE_URL` or pass `-Dqa.baseUrl=http://localhost:9090` to use another server. Admin credentials can be overridden with `QA_ADMIN_USER` and `QA_ADMIN_PASSWORD`. UI tests run headless by default.

## Run the API cases

From the repository root, run all Category API scenarios:

```powershell
mvn -f automation/pom.xml test "-Dcucumber.filter.tags=@CAT-API-016 or @CAT-API-017 or @CAT-API-018 or @CAT-API-019 or @CAT-API-020 or @CAT-API-021 or @CAT-API-022 or @CAT-API-023 or @CAT-API-024 or @CAT-API-025 or @CAT-API-026 or @CAT-API-027 or @CAT-API-028 or @CAT-API-029 or @CAT-API-030 or @CAT-API-33"
```

For one API case, use its tag, for example:

```powershell
mvn -f automation/pom.xml test "-Dcucumber.filter.tags=@CAT-API-016"
```

API scenarios use REST Assured through `CategoryApiClient`. They verify HTTP status codes, success flags, validation fields, result content, category ordering, authorization and deletion conflicts. They do not require browser screenshots.

## Check results and evidence

The [UI Cucumber HTML report](../evidence/225047K/ui-reports/cucumber.html), [JSON report](../evidence/225047K/ui-reports/cucumber.json) and [JUnit report](../evidence/225047K/ui-reports/cucumber.xml) preserve the UI run. The corresponding [API HTML report](../evidence/225047K/api-reports/cucumber.html), [JSON report](../evidence/225047K/api-reports/cucumber.json) and [JUnit report](../evidence/225047K/api-reports/cucumber.xml) preserve the API run. Maven initially writes reports to `automation/target/cucumber-reports/`; that directory is ignored and the next test run replaces its reports, so copy reports you need before running another suite.

Normal test execution evidence is the Cucumber report and the previously recorded results workbook. Screenshots are reserved for confirmed defects or unexpected UI behavior; no screenshots are created for normally passing cases. The Category-only hook uses the existing WebDriver, runs before the shared browser teardown, and captures only the confirmed CAT-UI-31 Reset defect under [`evidence/225047K/defects/`](../evidence/225047K/defects/). It verifies that the scenario failed and that `Indoor` remains in the search field after the Reset query has cleared. Filename collisions receive a numeric suffix rather than overwriting evidence. Other failing scenarios do not automatically produce screenshots.

Previously recorded outcomes are from the [existing team results workbook](../evidence/225081H/Plant-Test-Results-225081H.xlsx); that workbook was not modified. The current execution results below are from the isolated runs on 27 December 2026.

## Reset defect

**CAT-UI-31** — After searching for `Indoor` and clicking Reset, the search field still contained `Indoor`. The test expects an empty field and the default category list, so the assertion failed with expected empty text and observed `Indoor`. The [full-suite capture](../evidence/225047K/defects/CAT-UI-31-reset-keyword-remains-after-reset-prior-full-suite.png) and [targeted verification capture](../evidence/225047K/defects/CAT-UI-31-reset-keyword-remains-after-reset.png) show the retained keyword after Reset. The existing test tag `@CAT-UI-31` is retained; no application code was changed.

## Case register

“Previously recorded” refers to the workbook. “Current run” refers to the 27 December 2026 execution. `Implemented` means the scenario exists in the linked automation feature.

### UI

| Case ID | Automated scenario | Automation | Previously recorded | Current run | Defect evidence |
| --- | --- | --- | --- | --- | --- |
| [CAT-UI-001](../automation/src/test/resources/features/ui/category-management.feature#L4) | Paginated list, default ID order, row actions and Add Category | Implemented | Pass | Pass | — |
| [CAT-UI-002](../automation/src/test/resources/features/ui/category-management.feature#L14) | Partial, case-insensitive search | Implemented | Pass | Pass | — |
| [CAT-UI-003](../automation/src/test/resources/features/ui/category-management.feature#L22) | Filter by parent category | Implemented | Pass | Pass | — |
| [CAT-UI-004](../automation/src/test/resources/features/ui/category-management.feature#L32) | Sort by parent descending | Implemented | Pass | Pass | — |
| [CAT-UI-005](../automation/src/test/resources/features/ui/category-management.feature#L39) | Empty search message | Implemented | Pass | Pass | — |
| [CAT-UI-006](../automation/src/test/resources/features/ui/category-management.feature#L46) | Parent dropdown lists main categories only | Implemented | Pass | Pass | — |
| [CAT-UI-007](../automation/src/test/resources/features/ui/category-management.feature#L57) | Create a main category | Implemented | Pass | Pass | — |
| [CAT-UI-008](../automation/src/test/resources/features/ui/category-management.feature#L64) | Create a subcategory under Indoor | Implemented | Pass | Pass | — |
| [CAT-UI-009](../automation/src/test/resources/features/ui/category-management.feature#L72) | Reject an empty name | Implemented | Pass | Pass | — |
| [CAT-UI-010](../automation/src/test/resources/features/ui/category-management.feature#L79) | Reject a two-character name | Implemented | Pass | Pass | — |
| [CAT-UI-011](../automation/src/test/resources/features/ui/category-management.feature#L86) | Reject a duplicate main category | Implemented | Pass | Pass | — |
| [CAT-UI-012](../automation/src/test/resources/features/ui/category-management.feature#L94) | Rename Garden to Plants | Implemented | Pass | Pass | — |
| [CAT-UI-013](../automation/src/test/resources/features/ui/category-management.feature#L103) | Missing category edit page | Implemented | Pass | Pass | — |
| [CAT-UI-014](../automation/src/test/resources/features/ui/category-management.feature#L108) | Delete an unused category | Implemented | Pass | Pass | — |
| [CAT-UI-015](../automation/src/test/resources/features/ui/category-management.feature#L118) | Block deletion when a subcategory exists | Implemented | Pass | Pass | — |
| [CAT-UI-31](../automation/src/test/resources/features/ui/category-management.feature#L129) | Reset clears search keyword and restores list | Implemented | Fail | **Fail — Reset defect reproduced** | [Reset defect](../evidence/225047K/defects/CAT-UI-31-reset-keyword-remains-after-reset.png) |
| [CAT-UI-32](../automation/src/test/resources/features/ui/category-parent.feature#L4) | Cactus displays Indoor as its parent | Implemented | Pass | Pass | — |

### API

| Case ID | Automated scenario | Automation | Previously recorded | Current run |
| --- | --- | --- | --- | --- |
| [CAT-API-016](../automation/src/test/resources/features/api/category-management.feature#L4) | Default pagination and ID-ascending list | Implemented | Pass | Pass |
| [CAT-API-017](../automation/src/test/resources/features/api/category-management.feature#L13) | Partial name search | Implemented | Pass | Pass |
| [CAT-API-018](../automation/src/test/resources/features/api/category-management.feature#L22) | Case-insensitive search | Implemented | Pass | Pass |
| [CAT-API-019](../automation/src/test/resources/features/api/category-management.feature#L31) | Parent filter | Implemented | Pass | Pass |
| [CAT-API-020](../automation/src/test/resources/features/api/category-management.feature#L41) | Parent-name ascending sort with ID tie-breaks | Implemented | Pass | Pass |
| [CAT-API-021](../automation/src/test/resources/features/api/category-management.feature#L47) | Create a main category | Implemented | Pass | Pass |
| [CAT-API-022](../automation/src/test/resources/features/api/category-management.feature#L54) | Create a subcategory | Implemented | Pass | Pass |
| [CAT-API-023](../automation/src/test/resources/features/api/category-management.feature#L62) | Reject a missing category name | Implemented | Pass | Pass |
| [CAT-API-024](../automation/src/test/resources/features/api/category-management.feature#L69) | Reject a two-character name | Implemented | Pass | Pass |
| [CAT-API-025](../automation/src/test/resources/features/api/category-management.feature#L76) | Accept a ten-character name | Implemented | Pass | Pass |
| [CAT-API-026](../automation/src/test/resources/features/api/category-management.feature#L83) | Reject a duplicate main category | Implemented | Pass | Pass |
| [CAT-API-027](../automation/src/test/resources/features/api/category-management.feature#L91) | Reject a subcategory as parent | Implemented | Pass | Pass |
| [CAT-API-028](../automation/src/test/resources/features/api/category-management.feature#L99) | Reject a category as its own parent | Implemented | Pass | Pass |
| [CAT-API-029](../automation/src/test/resources/features/api/category-management.feature#L119) | Block deletion of a main category with two children | Implemented | Pass | Pass |
| [CAT-API-030](../automation/src/test/resources/features/api/category-management.feature#L112) | Forbid Client access to the Admin create endpoint | Implemented | Pass | Pass |
| [CAT-API-33](../automation/src/test/resources/features/api/category-management.feature#L105) | Reject a case-insensitive duplicate main category | Implemented | Pass | Pass |

### Execution environment

27 December 2026 · Windows 11 amd64 · JDK 21.0.13.1 · Maven 3.10.3 · Cucumber 7.20.1 · Selenium 4.27.0 · Chrome 159 · QA Training App at `http://localhost:8080`.

The full UI suite ran 17 scenarios: 16 passed and CAT-UI-31 failed on the known Reset behavior. The API suite ran 16 scenarios: all passed. A targeted rerun of `@CAT-UI-31` after the screenshot-policy update ran one scenario and reproduced the same expected assertion failure (`expected empty, observed Indoor`); the hook saved the defect screenshot. The targeted run writes to `automation/target/` and does not replace the archived full-suite reports. The UI and API fixture cleanup hooks completed; the read-only post-run category check found no test fixture names left. No application source, database configuration, shared browser hook or Plant Catalog file was changed.
