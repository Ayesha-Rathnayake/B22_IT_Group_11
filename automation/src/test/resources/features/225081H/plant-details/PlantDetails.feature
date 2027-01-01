@225081H @plantDetails @ui
Feature: Plant details and guest checkout navigation

  @PC-UI-012 @seeded @positive @smoke
  Scenario: Clicking Aloe Vera opens its details with the category path and stock
    Given a guest views the plant catalog
    When the visitor opens the card named "Aloe Vera"
    Then the visitor sees plant 1 named "Aloe Vera" in "Indoor > Succulents" priced "15.50"
    And the details show a green "In Stock" badge with Buy enabled
    And the details link reads "Back to Catalog"

  @PC-UI-013 @seeded @positive
  Scenario: A client can return from details to the catalog
    Given a signed-in client views the plant catalog
    When the visitor goes directly to plant 1
    And the visitor follows the back link
    Then the plant catalog is displayed at "/client/plants"

  @PC-UI-014 @seeded @positive
  Scenario: A guest who clicks Buy returns to the same purchase page after login
    Given a guest views details for plant 1 named "Aloe Vera"
    When the visitor clicks Buy on the details page
    Then the visitor reaches the client login page
    When the visitor signs in as a client
    Then the purchase page for plant 1 named "Aloe Vera" is displayed

  @PC-UI-015 @negative
  Scenario: An unknown plant ID displays the exact missing plant message
    When the visitor goes directly to plant 999999
    Then the missing plant message is "Plant not found"
