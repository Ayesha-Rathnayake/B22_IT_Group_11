Feature: Category Management API

  @CAT-API-016
  Scenario: Admin retrieves the default category list
    Given the Category Management API is available
    When the admin requests the category list
    Then the response status code should be 200
    And the category list response should be successful
    And the category list should use the default pagination
    And categories should be ordered by ID ascending
