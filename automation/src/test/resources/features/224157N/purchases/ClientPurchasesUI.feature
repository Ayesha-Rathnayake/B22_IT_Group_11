
@224157N @clientPurchases @ui
Feature: Client purchases UI

  @PUR-UI-001 @negative @security
  Scenario: Redirect unauthenticated guest to login
    Given the purchase UI visitor is not authenticated
    When the visitor opens the My Purchases page
    Then the purchase UI visitor should be redirected to login

  @PUR-UI-002 @positive @writes
  Scenario: Display correct purchase details in My Purchases
    Given a purchase UI test plant exists with stock 10
    And the client has completed an API purchase of 2 units
    And the purchase UI client is logged in
    When the visitor opens the My Purchases page
    Then the My Purchases table should be displayed
    And the My Purchases table should contain the required columns
    And the test purchase row should display the correct plant name
    And the test purchase row should display quantity 2
    And the test purchase row should display the correct unit price
    And the test purchase row should display the correct total price
    And the test purchase row should display a purchase date
    And the test purchase plant name should link to its Plant Details page

  @PUR-UI-003 @positive @writes
  Scenario: Display Buy Plant details and default quantity
    Given a purchase UI test plant exists with stock 10
    And the purchase UI client is logged in
    When the client opens the test Buy Plant page
    Then the purchase UI page title should be "Buy Plant"
    And the Buy Plant page should display the correct plant name
    And the Buy Plant page should display the correct unit price
    And the Buy Plant page should display available stock 10
    And the Buy Plant quantity input should be displayed
    And the Buy Plant quantity should default to 1
    And the Buy Plant total should equal the unit price
    And the Confirm Purchase button should be displayed and enabled
    And the Cancel Purchase button should be displayed

  @PUR-UI-004 @positive @writes
  Scenario: Automatically calculate total price when quantity changes
    Given a purchase UI test plant exists with stock 10
    And the purchase UI client is logged in
    When the client opens the test Buy Plant page
    And the client enters purchase quantity 3
    Then the displayed purchase total should equal the unit price multiplied by 3

  @PUR-UI-005 @positive @writes
  Scenario: Complete a purchase and redirect to My Purchases
    Given a purchase UI test plant exists with stock 10
    And the purchase UI client is logged in
    When the client opens the test Buy Plant page
    And the client confirms a purchase of 2 units
    Then the purchase UI client should be redirected to My Purchases
    And the purchase UI success message should be "Purchase completed successfully."
    And the completed UI purchase should appear in My Purchases
    And the test purchase row should display quantity 2
    And the test purchase row should display the correct total price

  @PUR-UI-006 @negative
  Scenario: Display an error for an invalid plant ID
    Given the purchase UI client is logged in
    When the client opens the Buy Plant page for a nonexistent plant
    Then the Buy Plant page should display a plant not found message

  @PUR-UI-007 @positive @writes
  Scenario: Display an empty purchase history for a client with no purchases
    Given a newly registered client exists with no purchases
    And the new purchase UI client is logged in
    When the visitor opens the My Purchases page
    Then the empty purchase history message should be "You have not made any purchases yet."
    And no purchase rows should be displayed
    And the Browse Plants button should be displayed

  @PUR-UI-008 @boundary @regression @writes
  Scenario: Calculate the correct total price for quantity ten or greater
    Given a purchase UI test plant exists with stock 20
    And the purchase UI client is logged in
    When the client opens the test Buy Plant page
    And the client enters purchase quantity 10
    Then the displayed purchase total should equal the unit price multiplied by 10

  @PUR-UI-009 @regression @writes
  Scenario: Display purchase date and time in Sri Lankan local time
    Given a purchase UI test plant exists with stock 10
    And the client has completed an API purchase of 1 unit
    And the purchase UI client is logged in
    When the visitor opens the My Purchases page
    Then the test purchase date should be displayed in Sri Lankan local time
    And the test purchase date should follow the required display format
