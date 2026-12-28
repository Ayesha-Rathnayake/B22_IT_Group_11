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

  @CAT-UI-002 @ui @category-fixture
  Scenario: Admin searches categories using a partial case-insensitive name
    Given the Category Management API is available
    And a main category named "Indoor" exists
    When the admin opens the category list
    And the admin searches for category "ind"
    Then the category list contains category "Indoor"

  @CAT-UI-003 @ui @category-fixture
  Scenario: Admin filters categories by parent
    Given the Category Management API is available
    And a main category named "Indoor" exists
    And a subcategory named "Cactus" exists under main category "Indoor"
    And a subcategory named "Flower" exists under main category "Indoor"
    When the admin opens the category list
    And the admin selects parent category "Indoor" in the UI
    Then only categories "Cactus" and "Flower" are displayed

  @CAT-UI-004 @ui
  Scenario: Admin sorts categories by parent descending
    Given categories with different parents and children exist for sorting
    When the admin opens the category list with all rows
    And the admin sorts categories by parent descending in the UI
    Then subcategories are sorted by parent descending and main categories are last

  @CAT-UI-005 @ui
  Scenario: Admin sees the empty category search message
    Given no category matches search term "zzzz"
    When the admin opens the category list
    And the admin searches for category "zzzz"
    Then the category list shows the empty message "No category found"

  @CAT-UI-006 @ui @category-fixture
  Scenario: Admin parent dropdown contains only main categories
    Given the Category Management API is available
    And a main category named "Indoor" exists
    And a subcategory named "Cactus" exists under main category "Indoor"
    And a subcategory named "Flower" exists under main category "Indoor"
    And a main category named "Outdoor" exists
    When the admin opens the Add Category form
    Then the Parent Category dropdown lists only main categories
    And the Parent Category dropdown includes "Indoor" and "Outdoor" but not "Cactus" or "Flower"

  @CAT-UI-007 @ui
  Scenario: Admin creates a main category without a parent
    Given no category named "Garden" exists
    When the admin creates main category "Garden" through the UI
    Then the category creation message confirms success
    And main category "Garden" is listed without a parent

  @CAT-UI-008 @ui
  Scenario: Admin creates a subcategory under Indoor
    Given a main category named "Indoor" is available for the UI
    And no category named "Herbs" exists
    When the admin creates subcategory "Herbs" under "Indoor" through the UI
    Then the category creation message confirms success
    And subcategory "Herbs" is listed under parent "Indoor"

  @CAT-UI-009 @ui
  Scenario: Admin cannot submit a category without a name
    Given the category count is recorded
    When the admin submits the Add Category form with an empty name
    Then the category name validation message is "Category name is required"
    And the category count is unchanged

  @CAT-UI-010 @ui
  Scenario: Admin cannot submit a two-character category name
    Given the category count is recorded
    When the admin submits the Add Category form with name "AB"
    Then the category name validation message is "Category name must be between 3 and 10 characters"
    And the category count is unchanged

  @CAT-UI-011 @ui @category-fixture
  Scenario: Admin cannot create a duplicate main category
    Given the Category Management API is available
    And a main category named "Indoor" exists
    When the admin submits the Add Category form with name "Indoor"
    Then the category name validation message is "Category name already exists"
    And there should be exactly one main category named "Indoor"

  @CAT-UI-012 @ui
  Scenario: Admin edits Garden and renames it to Plants
    Given no category named "Garden" exists
    And no category named "Plants" exists
    And a main category named "Garden" is created as an edit fixture
    When the admin edits category "Garden" to "Plants" through the UI
    Then the category update message confirms success
    And the category list contains "Plants" and not "Garden"

  @CAT-UI-013 @ui
  Scenario: Admin cannot edit a missing category
    When the admin opens the edit page for category ID 99999
    Then the category not found message is "Category not found"

  @CAT-UI-014 @ui
  Scenario: Admin deletes an unused category
    Given no category named "Temporary" exists
    And a main category named "Temporary" is created as a delete fixture
    When the admin requests deletion of category "Temporary"
    Then the deletion confirmation prompt is "Are you sure you want to delete the category \"Temporary\"?"
    When the admin confirms the deletion
    Then the category deletion message is "Category deleted successfully"
    And the category list does not contain "Temporary"

  @CAT-UI-015 @ui
  Scenario: Admin cannot delete a category with a subcategory
    Given no category named "Herbs" exists
    And no category named "Basil" exists
    And a main category named "Herbs" is created as a delete fixture
    And subcategory "Basil" is created under "Herbs" as a deletion-blocked fixture
    When the admin requests deletion of category "Herbs"
    Then the deletion confirmation prompt is "Are you sure you want to delete the category \"Herbs\"?"
    When the admin confirms the deletion
    Then the category deletion is blocked with message "Category cannot be deleted because it has 1 sub-category."
    And category "Herbs" and subcategory "Basil" remain listed

  @CAT-UI-31 @ui
  Scenario: Admin Reset clears the category search keyword
    Given a main category named "Indoor" is available for the UI
    When the admin opens the category list
    And the admin records the default category list
    And the admin searches for category "Indoor"
    Then the category search keyword is "Indoor"
    When the admin clicks Reset on the category list
    Then the category search keyword is empty
    And the default category list is restored
