@225081H @plantStock @ui @writes
Feature: Stock badges and buying the last unit

  @PC-UI-32 @regression @boundary
  Scenario: A sold-out Rose must show a red badge and prevent buying
    Given a test "Rose" exists with 0 units
    And a signed-in client views the plant catalog
    When the client searches for the test plant
    Then the test card should show a red "Out of Stock" badge with Buy disabled

  @PC-UI-33 @boundary @positive
  Scenario: Exactly five Roses qualify for the green in-stock badge
    Given a test "Rose" exists with 5 units
    And a signed-in client views the plant catalog
    When the client searches for the test plant
    Then the test card should show a green "In Stock" badge with Buy enabled

  @PC-UI/API-31 @api @regression @BUG-PC-001
  Scenario: Buying the last Apple Tree reduces inventory and prevents another purchase
    Given a test "Apple Tree" exists with 1 unit
    And a signed-in client views the plant catalog
    When the client searches for the test plant
    And the client opens its details and buys the last unit
    Then My Purchases records 1 unit of the test plant
    And admin stock should be 0 and both details and the refreshed catalog should show the plant as sold out
