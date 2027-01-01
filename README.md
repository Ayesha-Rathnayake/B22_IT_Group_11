# B22 IT Group 11 - QA Automation

This repository is for a university group assignment to automate API and UI testing for the QA Training App. The team is building a shared test automation framework using **Java** and **Maven**, with the goal of producing clear, maintainable tests and useful test reports.

## Team Workflow

- **main** contains stable and final integrated versions of the project.
- **develop** is the shared integration branch used to combine completed work.
- **feature branches** are used by individual members to implement their assigned modules.
- Members create pull requests from their feature branches into **develop** for review and integration.
- After integration and validation, stable changes can be merged from **develop** into **main**.

## Project Structure

```text
B22_IT_Group_11/
|-- automation/
|   |-- pom.xml
|   |-- src/
|       |-- test/
|           |-- java/
|           |   |-- runners/
|           |   |-- stepdefinitions/
|           |   |-- pages/
|           |   |-- api/
|           |   |-- hooks/
|           |   |-- utils/
|           |-- resources/
|               |-- features/
|               |   |-- 225081H/
|               |   |   |-- plant-catalog/
|               |   |   |-- plant-details/
|               |   |   |-- plant-stock/
|               |   |-- ui/
|               |   |-- api/
|               |-- testdata/
|-- test-cases/
|-- docs/
|-- evidence/
|-- README.md
|-- .gitignore
```

The Maven module is in `automation/`. Cucumber discovers feature files recursively, so each member can group UI and API scenarios under their own folder.

For **225081H**, browse [Plant Catalog](automation/src/test/resources/features/225081H/plant-catalog/), [Plant Details](automation/src/test/resources/features/225081H/plant-details/) or [Plant Stock](automation/src/test/resources/features/225081H/plant-stock/). The corresponding [step definitions](automation/src/test/java/stepdefinitions/plants/) and [page objects](automation/src/test/java/pages/plants/) are grouped under `plants/`.

## Prerequisites

Install the following tools before contributing:

- **Java JDK 21**
- **Apache Maven**
- **Git**
- **Visual Studio Code**

It is recommended to use a Git client or VS Code's built-in source-control tools and to add Java and Maven-related extensions in VS Code.

## Getting Started

### Run all UI and API scenarios with an isolated database

On macOS or Linux, install JDK 21, Maven, Chrome, Bash, MySQL Server and client
(`mysqld` and `mysql`), curl and OpenSSL. Use the training JAR that includes
the browser UI. From the repository root run

```sh
./automation/run-isolated.sh all "/path/to/qa-training-app.jar"
```

The script starts its own MySQL server on 127.0.0.1 port 33891 and a copy of
the app on a free local port. Override the database port with
`CATALOG_DB_PORT=33892` if needed. It generates credentials for
`qa_training_app_test` and supplies the app URL, JDBC URL and MySQL socket
to the tests. You can leave your usual app and database running. No `.env`
file is required. Plain `mvn test` still uses your existing environment.

The runner enables sales writes and runs scenarios sequentially. Before each
scenario the database hook verifies the temporary server UUID and schema,
restores the initial users and clears application records. Catalog, plant
management and purchase history cases load their own fixtures. Keep scenario
parallelism disabled because all scenarios share the temporary server.

The server and app stop and their temporary data is removed when the script
exits, including after test failures. Open
`automation/target/cucumber-reports/cucumber.html` for results. The tests
can also update screenshots under `evidence/`. Save previous results first.
The Windows Jenkins job has its own configuration and does not invoke this script.

### Plant catalog only

Run the [225081H Plant Catalog and Plant Details suite](docs/225081H-plant-catalog.md) with Cucumber, Selenium and REST Assured. The guide includes the 33 case IDs, test data, results and screenshots.

For the nine checks that work without the 15-plant dataset or inventory changes, start the training app on port 8080 and run from the repository root with Chrome installed.

```sh
mvn -f automation/pom.xml test "-Dcucumber.filter.tags=@225081H and not @seeded and not @writes"
```

Use the [isolated runner](automation/run-plant-catalog.sh) for the full suite. An unfiltered Maven run includes `@writes` scenarios and can create a permanent purchase in the configured store.

## Jenkins CI

The `QA-Training-App-Automation` Jenkins job polls the GitHub
`feature/jenkins-cicd` branch on the configured `H/5 * * * *` schedule
(approximately every five minutes). When Jenkins detects a new commit, it
automatically starts the pipeline to validate the environment, compile the
automation tests, run the configured safe Cucumber subset, and publish the
reports. If no changes are detected, the polling check does not start a build.
