Feature: Category Management UI

  @CAT-UI-001 @ui
  Scenario: Admin views the paginated category list
    Given more than 10 categories exist
    When the admin opens the category list
    Then the first page shows 10 categories
    And category IDs are sorted in ascending order by default
    And category pagination is available
    And every category row has Edit and Delete actions
    And the Add Category button is visible
