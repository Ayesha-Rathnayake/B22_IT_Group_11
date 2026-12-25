Feature: Framework smoke test

  Scenario: Execute a basic assertion
    Given the framework smoke test is ready
    When a basic calculation is performed
    Then the result should be 4
