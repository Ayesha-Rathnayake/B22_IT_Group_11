@225081H @plantDetails @api
Feature: Public plant details API

  Background:
    Given the public plant API client is configured

  @seeded @positive
  Scenario Outline: <role> sees the correct details for <name>
    When the "<role>" requests public details for plant <id>
    Then the plant API succeeds with "Plant retrieved successfully"
    And the API details identify "<name>" with ID <id>
    And stock is "<status>" labelled "<label>" with quantity <visible> and canBuy <buy>

    @PC-API-009
    Examples: Quantity 10 is hidden
      | role   | id | name      | status   | label    | visible | buy  |
      | Client | 1  | Aloe Vera | IN_STOCK | In Stock | null    | true |

    @PC-API-010
    Examples: Quantity 3 is shown
      | role  | id | name            | status    | label       | visible | buy  |
      | Guest | 2  | Fiddle Leaf Fig | LOW_STOCK | Only 3 left | 3       | true |

    @PC-API-011
    Examples: Quantity 0 prevents buying
      | role  | id | name        | status       | label        | visible | buy   |
      | Admin | 3  | Bonsai Tree | OUT_OF_STOCK | Out of Stock | null    | false |

  @PC-API-013 @negative
  Scenario: A missing plant returns a concise error
    When the "Guest" requests public details for plant 999999
    Then the plant API returns only error 404 with "Plant not found"
