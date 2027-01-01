@225081H @plantCatalog @ui
Feature: Client plant catalog

  @PC-UI-001 @smoke @positive
  Scenario: A guest visiting the client home is redirected to the catalog
    When a guest opens the client home
    Then the plant catalog is displayed at "/client/plants"

  @PC-UI-002 @seeded @positive
  Scenario: Guests see twelve plants in name order on the first page
    Given a guest views the plant catalog
    Then page 1 shows 12 plant cards alphabetically from "Aloe Vera" to "Rose Bush"

  @PC-UI-003 @seeded @positive
  Scenario: A client can browse the remaining plants on the second page
    Given a signed-in client views the plant catalog
    When the visitor selects catalog page 2
    Then the active catalog page is 2
    And the catalog shows exactly "Rubber Plant, Snake Plant, Spider Plant" in order

  @PC-UI-004 @seeded @positive
  Scenario: Guest search matches partial names regardless of case
    Given a guest views the plant catalog
    When the visitor searches for "pLaNt"
    Then the catalog shows exactly "Jade Plant, Rubber Plant, Snake Plant, Spider Plant" in order

  @PC-UI-005 @negative
  Scenario: A search with no matches shows an empty catalog
    Given a guest views the plant catalog
    When the visitor searches for "ZzzNoMatch"
    Then the empty catalog says "No plants found"

  @PC-UI-006 @seeded @positive
  Scenario: The main category filter includes both Indoor subcategories
    Given a guest views the plant catalog
    When the visitor filters plants by "All Indoor"
    Then only these plant categories are displayed
      | Indoor > Succulents | 5 |
      | Indoor > Ferns      | 6 |
    And the catalog excludes "Lavender, Orchid, Peace Lily, Rose Bush"

  @PC-UI-007 @seeded @positive
  Scenario: A client can narrow the catalog to Succulents
    Given a signed-in client views the plant catalog
    When the visitor filters plants by "Succulents"
    Then the catalog shows exactly "Aloe Vera, Bonsai Tree, Cactus, Jade Plant, Snake Plant" in order
    And only these plant categories are displayed
      | Indoor > Succulents | 5 |

  @PC-UI-008 @seeded @positive
  Scenario: Guest price sorting uses descending order and two decimals
    Given a guest views the plant catalog
    When the visitor sorts by price from high to low
    Then catalog prices descend with two decimals starting with
      | Orchid      | 50.00 |
      | Bonsai Tree | 45.99 |
      | Monstera    | 35.00 |

  @PC-UI-009 @seeded @positive
  Scenario: A guest sees an in-stock badge without the exact count of 12
    Given a guest views the plant catalog
    Then "Monstera" shows a green "In Stock" badge with Buy enabled

  @PC-UI-010 @seeded @boundary
  Scenario: A client sees the three remaining units
    Given a signed-in client views the plant catalog
    Then "Fiddle Leaf Fig" shows an orange "Only 3 left" badge with Buy enabled

  @PC-UI-011 @seeded @boundary @regression
  Scenario: A disabled Buy button prevents navigation for a sold-out plant
    Given a signed-in client views the plant catalog
    When the client tries to buy "Bonsai Tree" from the catalog
    Then the card should have a red "Out of Stock" badge and a disabled Buy button that prevents navigation
