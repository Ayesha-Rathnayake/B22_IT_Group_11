
@224157N @clientPurchases @api
Feature: Client purchases API

  @PUR-API-001 @positive @writes
  Scenario: Successfully purchase a plant within available stock
    Given a purchase test plant exists with stock 10
    And the purchase API requester is "Client"
    When the requester purchases 1 unit of the test plant
    Then the purchase response status should be 201
    And the purchase response success should be true
    And the purchase response message should be "Purchase completed successfully."
    And the purchase response should contain the correct purchase details
    And the new purchase should appear in the client's purchase history
    And the test plant stock should be 9

  @PUR-API-002 @negative @boundary @writes
  Scenario: Reject purchase when quantity exceeds available stock
    Given a purchase test plant exists with stock 3
    And the purchase API requester is "Client"
    When the requester purchases 4 units of the test plant
    Then the purchase response status should be 400
    And the purchase response success should be false
    And the purchase error for "quantity" should be "Only 3 items available in stock"
    And the test plant stock should be 3
    And no new sale should exist for the test plant

  @PUR-API-003 @negative @writes
  Scenario: Reject purchase of an out-of-stock plant
    Given a purchase test plant exists with stock 0
    And the purchase API requester is "Client"
    When the requester purchases 1 unit of the test plant
    Then the purchase response status should be 409
    And the purchase response success should be false
    And the purchase response message should be "This plant is out of stock"
    And the test plant stock should be 0
    And no new sale should exist for the test plant

  @PUR-API-004 @negative @boundary @writes
  Scenario: Reject purchase with zero quantity
    Given a purchase test plant exists with stock 10
    And the purchase API requester is "Client"
    When the requester purchases 0 units of the test plant
    Then the purchase response status should be 400
    And the purchase response success should be false
    And the purchase error for "quantity" should be "Quantity must be greater than 0"
    And the test plant stock should be 10
    And no new sale should exist for the test plant

  @PUR-API-005 @negative @security @writes
  Scenario: Reject purchase without an authentication token
    Given a purchase test plant exists with stock 10
    And the purchase API requester is "Guest"
    When the requester purchases 1 unit of the test plant
    Then the purchase response status should be 401
    And the purchase response success should be false
    And the purchase response message should be "Authentication required"
    And the test plant stock should be 10
    And no new sale should exist for the test plant

  @PUR-API-006 @negative @security @writes
  Scenario: Reject purchase using an Admin token
    Given a purchase test plant exists with stock 10
    And the purchase API requester is "Admin"
    When the requester purchases 1 unit of the test plant
    Then the purchase response status should be 403
    And the purchase response success should be false
    And the purchase response message should be "You do not have permission to access this resource"
    And the test plant stock should be 10
    And no new sale should exist for the test plant

  @PUR-API-007 @positive @sorting @writes
  Scenario: Retrieve purchases with the newest purchase first
    Given a purchase test plant exists with stock 10
    And the purchase API requester is "Client"
    And the client has purchased 1 unit followed by 3 units of the test plant
    When the client retrieves purchase history without query parameters
    Then the purchase response status should be 200
    And the purchase response success should be true
    And the purchase response message should be "Purchases retrieved successfully"
    And the newest test purchase should appear first with quantity 3
    And the purchase history should be sorted by purchase date descending

  @PUR-API-008 @negative @boundary
  Scenario: Reject purchase history request with invalid page size
    Given the purchase API requester is "Client"
    When the client retrieves purchase history with page 1 and size 101
    Then the purchase response status should be 400
    And the purchase response success should be false
    And the purchase response message should be "Size must be between 1 and 100"

  @PUR-API-009 @negative @security @regression
  Scenario: Retrieve only purchases belonging to the authenticated client
    Given the purchase API requester is "Client"
    And purchase records belonging to another client exist in the database
    When the client retrieves all pages of purchase history
    Then the purchase response status should be 200
    And the purchase response success should be true
    And all returned purchase IDs should belong to the authenticated client
    And the returned purchase IDs should match the client's database purchase IDs
