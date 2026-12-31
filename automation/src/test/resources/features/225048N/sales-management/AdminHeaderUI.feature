@225048N @salesManagement @ui
Feature: Admin application header

  # SRS 2.1: the workbook records the spelling "QA Traning App".
  @AD-UI-017 @regression @knownDefect
  Scenario: Display the correctly spelled Admin application name
    Given an admin is signed in for sales UI
    Then the Admin header should display "QA Training App · Admin"
