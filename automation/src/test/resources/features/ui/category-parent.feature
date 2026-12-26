Feature: Category parent display

  @CAT-UI-32 @ui @category-fixture
  Scenario: Admin sees the parent of a subcategory
    Given the Category Management API is available
    And a main category named "Indoor" exists
    And a subcategory named "Cactus" exists under main category "Indoor"
    When the admin opens the category list
    Then subcategory "Cactus" is listed under parent "Indoor"
