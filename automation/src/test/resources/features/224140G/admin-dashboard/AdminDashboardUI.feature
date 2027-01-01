@224140G @ui @admin-dashboard @batch224140G
Feature: Admin Dashboard UI

  Background:
    Given the 224140G admin is signed in

  @AD-UI-013
  Scenario: AD-UI-013 - Verify main category and sub-category summary counts
    Given the 224140G fixture "AD-UI-013" is prepared
    When the 224140G admin checks the Category Management records
    And the 224140G admin opens Dashboard
    Then the 224140G category summary matches the category records

  @AD-UI-014
  Scenario: AD-UI-014 - Verify total plant and low-stock plant counts
    Given the 224140G fixture "AD-UI-014" is prepared
    When the 224140G admin checks the Plant Management records
    And the 224140G admin opens Dashboard
    Then the 224140G plant summary matches the plant records

  @AD-UI-015
  Scenario: AD-UI-015 - Verify total sales count and revenue
    Given the 224140G fixture "AD-UI-015" is prepared
    When the 224140G admin checks the Sales Management records
    And the 224140G admin opens Dashboard
    Then the 224140G sales summary matches the sales records

  @AD-UI-016
  Scenario: AD-UI-016 - Verify View Users button navigates to User Management
    Given the 224140G fixture "AD-UI-016" is prepared
    When the 224140G admin opens Dashboard
    And the 224140G admin selects View users
    Then the 224140G User Management destination is correct