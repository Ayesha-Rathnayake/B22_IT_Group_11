Feature: Category Management API

  @CAT-API-016
  Scenario: Admin retrieves the default category list
    Given the Category Management API is available
    When the admin requests the category list
    Then the response status code should be 200
    And the category list response should be successful
    And the category list should use the default pagination
    And categories should be ordered by ID ascending

  @CAT-API-017 @category-fixture
  Scenario: Admin searches categories with a partial name
    Given the Category Management API is available
    And a main category named "Indoor" exists
    When the admin searches categories with "Ind"
    Then the response status code should be 200
    And the category list response should be successful
    And the category list should contain "Indoor" and not "Outdoor"

  @CAT-API-018 @category-fixture
  Scenario: Admin searches categories case-insensitively
    Given the Category Management API is available
    And a main category named "Indoor" exists
    When the admin searches categories with "INDOOR"
    Then the response status code should be 200
    And the category list response should be successful
    And the category list should contain "Indoor" and not "Outdoor"

  @CAT-API-019 @category-fixture
  Scenario: Admin filters categories by parent
    Given the Category Management API is available
    And a main category named "Indoor" exists
    And a subcategory named "Cactus" exists under main category "Indoor"
    When the admin filters categories by parent "Indoor"
    Then the response status code should be 200
    And the category list response should be successful
    And all category results should belong to parent "Indoor"

  @CAT-API-020
  Scenario: Admin sorts categories by parent name ascending
    Given the Category Management API is available
    When the admin requests categories sorted by parent name ascending for CAT-API-020
    Then categories should be sorted by parent name ascending with ID tie-breaks

  @CAT-API-021 @category-fixture
  Scenario: Admin creates a main category
    Given the Category Management API is available
    When the admin creates main category "Garden"
    Then the response status code should be 201
    And the category list response should be successful

  @CAT-API-022 @category-fixture
  Scenario: Admin creates Herbs under Indoor
    Given the Category Management API is available
    And a main category named "Indoor" exists
    When the admin creates subcategory "Herbs" under main category "Indoor"
    Then the response status code should be 201
    And the category list response should be successful

  @CAT-API-023
  Scenario: Admin rejects a category without a name
    Given the Category Management API is available
    When the admin submits a category without a name
    Then the response status code should be 400
    And the validation response should report "Category name is required" for category name

  @CAT-API-024
  Scenario: Admin rejects a two-character category name
    Given the Category Management API is available
    When the admin creates category "AB"
    Then the response status code should be 400
    And the validation response should report "Category name must be between 3 and 10 characters" for category name

  @CAT-API-025 @category-fixture
  Scenario: Admin creates an exactly ten-character category name
    Given the Category Management API is available
    When the admin creates category "Succulents"
    Then the response status code should be 201
    And the category list response should be successful

  @CAT-API-026 @category-fixture
  Scenario: Admin rejects a duplicate main category
    Given the Category Management API is available
    And a main category named "Indoor" exists
    When the admin creates main category "Indoor"
    Then the duplicate response should be a conflict
    And there should be exactly one main category named "Indoor"

  @CAT-API-027 @category-fixture
  Scenario: Admin rejects a subcategory used as a parent
    Given the Category Management API is available
    And a main category named "Indoor" exists
    And a subcategory named "Cactus" exists under main category "Indoor"
    When the admin creates category "Invalid" under subcategory "Cactus"
    Then the parent validation response should report "Parent category must be a main category"

  @CAT-API-028 @category-fixture
  Scenario: Admin rejects a category as its own parent
    Given the Category Management API is available
    When the admin assigns category "Garden" as its own parent
    Then the parent validation response should report "A category cannot be its own parent"

  @CAT-API-33 @category-fixture
  Scenario: Admin rejects a case-insensitive duplicate main category
    Given the Category Management API is available
    And a main category named "Indoor" exists
    When the admin creates main category "indoor"
    Then the duplicate response should be a conflict
    And there should be exactly one main category named "Indoor"

  @CAT-API-030
  Scenario: Client cannot create a category through the admin endpoint
    Given the Category Management API is available
    When the client creates category "Client"
    Then the authorization response should be forbidden with success false
    And no category named "Client" should have been created

  @CAT-API-029 @category-fixture
  Scenario: Admin cannot delete a main category with two subcategories
    Given the Category Management API is available
    When the admin deletes main category "Garden" with two subcategories
    Then the deletion conflict should report "Category cannot be deleted because it has 2 sub-categories."

