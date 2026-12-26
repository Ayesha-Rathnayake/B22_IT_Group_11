@225081H @plantCatalog @api
Feature: Public plant catalog API

  Background:
    Given the public plant API client is configured

  @PC-API-001 @seeded @positive @smoke
  Scenario: Guests get the first twelve plants alphabetically by default
    When a guest requests the public plant catalog
    Then the plant API succeeds with "Plants retrieved successfully"
    And catalog page 1 has size 12, 15 total plants and 2 pages
    And the API lists 12 plants alphabetically from "Aloe Vera" to "Rose Bush"

  @PC-API-002 @seeded @positive
  Scenario: Guests get main categories and their children in alphabetical order
    When a guest requests the public plant categories
    Then the plant API succeeds with "Categories retrieved successfully"
    And these are the ordered categories and subcategories
      | Indoor  | Ferns, Succulents |
      | Outdoor | Flowers           |

  @PC-API-003 @seeded @positive
  Scenario: Partial name search ignores case
    When a guest requests the public plant catalog with
      | search | aLoE |
    Then the plant API succeeds with "Plants retrieved successfully"
    And the API returns 1 matching plant
    And the only result is "Aloe Vera" with ID 1

  @PC-API-004 @negative
  Scenario: Percent and underscore are literal characters in a search
    When a guest requests the public plant catalog with
      | search | %_ |
    Then the plant API succeeds with "Plants retrieved successfully"
    And the API returns 0 matching plants

  @PC-API-005 @seeded @positive
  Scenario: Filtering by Indoor includes both subcategories
    When a guest requests the public plant catalog with
      | categoryId | 1 |
    Then the plant API succeeds with "Plants retrieved successfully"
    And the API returns 11 matching plants
    And every API result belongs to "Indoor" with the following category counts
      | 2 | 5 |
      | 3 | 6 |

  @PC-API-006 @seeded @positive
  Scenario: Filtering by Succulents excludes sibling categories
    When a guest requests the public plant catalog with
      | categoryId | 2 |
    Then the plant API succeeds with "Plants retrieved successfully"
    And the API returns 5 matching plants
    And every API result is in category 2 named "Succulents"

  @PC-API-007 @seeded @positive
  Scenario: Descending price sort breaks equal prices by ascending ID
    When a guest requests the public plant catalog with
      | sortBy  | price |
      | sortDir | desc  |
      | size    | 15    |
    Then the plant API succeeds with "Plants retrieved successfully"
    And the API returns 15 matching plants
    And prices descend from "Orchid" at 50.00 to "Cactus" at 6.50
    And "Fiddle Leaf Fig" ID 2 immediately precedes "Spider Plant" ID 5 at 20.00

  @PC-API-008 @seeded @boundary
  Scenario: A page past the end is empty and marked last
    When a guest requests the public plant catalog with
      | page | 5  |
      | size | 12 |
    Then the plant API succeeds with "Plants retrieved successfully"
    And catalog page 5 has size 12, 15 total plants and 2 pages
    And the API page is empty and marked last

  @PC-API-012 @negative
  Scenario: An invalid bearer token is ignored on the public catalog
    When the public plant catalog is requested with token "invalid.jwt.token"
    Then the plant API succeeds with "Plants retrieved successfully"

  @PC-API-014 @negative @boundary
  Scenario: Page size above the maximum is rejected
    When a guest requests the public plant catalog with
      | page | 1   |
      | size | 101 |
    Then the plant API returns only error 400 with "Size must be between 1 and 100"

  @PC-API-015 @negative
  Scenario: The public catalog does not accept POST
    When a guest posts the following JSON to the public plant catalog
      """
      {"name":"Test","categoryId":2,"price":10.00,"quantity":5}
      """
    Then the plant API returns only error 405 with "Method POST is not supported for this endpoint"
