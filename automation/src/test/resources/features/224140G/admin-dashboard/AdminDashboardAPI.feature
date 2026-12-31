@224140G @api @admin-dashboard
Feature: Admin Dashboard API

  Background:
    Given the admin is authenticated for dashboard API

  @AD-API-012
  Scenario: AD-API-012 - Retrieve accurate dashboard summary
    Given the dashboard client account has status "ACTIVE"
    When the admin requests the dashboard summary
    Then the dashboard response should be successful
    And the dashboard category counts should be 0 and 0
    And the dashboard plant counts should be 0 and 0
    And the dashboard sales count should be 0 with revenue 0
    And the dashboard user counts should be 1 total 1 active and 0 inactive

  @AD-API-014
  Scenario: AD-API-014 - Verify dashboard counts after deactivation
    Given the dashboard client account has status "ACTIVE"
    When the admin requests the dashboard summary
    Then the dashboard response should be successful
    And the dashboard user counts should be 1 total 1 active and 0 inactive
    When the admin changes the dashboard client status to "INACTIVE"
    Then the dashboard client status update should be successful
    When the admin requests the dashboard summary
    Then the dashboard response should be successful
    And the dashboard user counts should be 1 total 0 active and 1 inactive

  @AD-API-015
  Scenario: AD-API-015 - Verify dashboard counts after activation
    Given the dashboard client account has status "INACTIVE"
    When the admin changes the dashboard client status to "ACTIVE"
    Then the dashboard client status update should be successful
    When the admin requests the dashboard summary
    Then the dashboard response should be successful
    And the dashboard user counts should be 1 total 1 active and 0 inactive