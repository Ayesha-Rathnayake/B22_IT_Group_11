# B22 IT Group 11 - QA Automation

This repository is for a university group assignment to automate API and UI testing for the QA Training App. The team is building a shared test automation framework using **Java** and **Maven**, with the goal of producing clear, maintainable tests and useful test reports.

## Team Workflow

- **main** contains stable and final integrated versions of the project.
- **develop** is the shared integration branch used to combine completed work.
- **feature branches** are used by individual members to implement their assigned modules.
- Members create pull requests from their feature branches into **develop** for review and integration.
- After integration and validation, stable changes can be merged from **develop** into **main**.

## Planned Project Structure

> **Note:** The following structure is planned and has not yet been implemented.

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
|               |   |-- ui/
|               |   |-- api/
|               |-- testdata/
|-- test-cases/
|-- docs/
|-- evidence/
|-- README.md
|-- .gitignore
```

This structure is a future organization plan for the Maven automation project and its supporting documentation. It does not represent folders or files that have already been created.

## Prerequisites

Install the following tools before contributing:

- **Java JDK 21**
- **Apache Maven**
- **Git**
- **Visual Studio Code**

It is recommended to use a Git client or VS Code's built-in source-control tools and to add Java and Maven-related extensions in VS Code.

## Getting Started

At this stage, only the repository documentation and ignore rules are in place. Maven project setup, test automation code, and test folders will be added in later work.
