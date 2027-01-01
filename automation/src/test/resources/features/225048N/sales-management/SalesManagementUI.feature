@225048N @salesManagement @ui
Feature: Admin Sales Management UI

  # SRS 6.5.2
  @SM-UI-001 @positive @writes
  Scenario: Sell a plant using a valid quantity
    Given a sales UI test plant "Aloe Vera" with stock 10
    And an admin is signed in for sales UI
    When the admin opens the Sell Plant page
    And the admin selects the sales UI test plant
    And the admin enters sales quantity "3"
    And the admin clicks Sell
    Then the sales UI should return to the Sales list
    And the sales UI success message should be "Sale completed successfully"
    And the sales UI test sale should show quantity 3 and total 75.00 with customer Admin
    And the most recent sales UI test sale should be the first row

  @SM-UI-002 @positive @writes
  Scenario: Display only in-stock plants sorted by name
    Given sales UI dropdown fixtures with stocks 10, 0, 4 and 5
    And an admin is signed in for sales UI
    When the admin opens the Sell Plant page
    Then the sales dropdown should contain only in-stock plants in alphabetical order

  @SM-UI-003 @negative @writes
  Scenario: Require a plant to be selected
    Given a sales UI test plant "Aloe Vera" with stock 10
    And an admin is signed in for sales UI
    When the admin opens the Sell Plant page
    And the admin leaves the sales plant unselected
    And the admin enters sales quantity "1"
    And the admin clicks Sell
    Then the sales UI "plantId" field should show "Plant is required"
    And no sale should be created by the empty plant form
    And the sales UI test plant should have stock 10 and no sale

  @SM-UI-004 @negative @writes
  Scenario: Require a quantity
    Given a sales UI test plant "Aloe Vera" with stock 10
    And an admin is signed in for sales UI
    When the admin opens the Sell Plant page
    And the admin selects the sales UI test plant
    And the admin enters sales quantity ""
    And the admin clicks Sell
    Then the sales UI "quantity" field should show "Quantity is required"
    And the sales UI test plant should have stock 10 and no sale

  @SM-UI-005 @negative @boundary @writes
  Scenario: Reject zero quantity
    Given a sales UI test plant "Aloe Vera" with stock 10
    And an admin is signed in for sales UI
    When the admin opens the Sell Plant page
    And the admin selects the sales UI test plant
    And the admin enters sales quantity "0"
    And the admin clicks Sell
    Then the sales UI "quantity" field should show "Quantity must be greater than 0"
    And the sales UI test plant should have stock 10 and no sale

  @SM-UI-006 @negative @writes
  Scenario: Reject decimal quantity
    Given a sales UI test plant "Aloe Vera" with stock 10
    And an admin is signed in for sales UI
    When the admin opens the Sell Plant page
    And the admin selects the sales UI test plant
    And the admin enters sales quantity "2.5"
    And the admin clicks Sell
    Then the sales UI "quantity" field should show "Quantity must be a whole number"
    And the sales UI test plant should have stock 10 and no sale

  @SM-UI-007 @negative @boundary @writes
  Scenario: Reject quantity greater than stock
    Given a sales UI test plant "Aloe Vera" with stock 10
    And an admin is signed in for sales UI
    When the admin opens the Sell Plant page
    And the admin selects the sales UI test plant
    And the admin enters sales quantity "11"
    And the admin clicks Sell
    Then the sales UI "quantity" field should show "Only 10 items available in stock"
    And the sales UI test plant should have stock 10 and no sale

  @SM-UI-008 @positive @boundary @writes
  Scenario: Sell the entire stock and remove plant from dropdown
    Given a sales UI test plant "Cactus" with stock 4
    And a second sales UI control plant with stock 1
    And an admin is signed in for sales UI
    When the admin opens the Sell Plant page
    And the admin selects the sales UI test plant
    And the admin enters sales quantity "4"
    And the admin clicks Sell
    Then the sales UI should return to the Sales list
    And the sales UI success message should be "Sale completed successfully"
    And the sold-out sales UI test plant should no longer be in the dropdown

  @SM-UI-009 @positive @writes
  Scenario: Verify stock reduction in the Plants list
    Given a sales UI test plant "Aloe Vera" with stock 10
    And an admin is signed in for sales UI
    When the admin opens the Sell Plant page
    And the admin selects the sales UI test plant
    And the admin enters sales quantity "3"
    And the admin clicks Sell
    Then the sales UI should return to the Sales list
    And the sales UI success message should be "Sale completed successfully"
    And the Plants list should display stock 7 for the sales UI test plant

  @SM-UI-010 @positive @writes
  Scenario: Cancel a sale without modifying stock
    Given a sales UI test plant "Aloe Vera" with stock 10
    And an admin is signed in for sales UI
    When the admin opens the Sell Plant page
    And the admin selects the sales UI test plant
    And the admin enters sales quantity "2"
    And the admin cancels the sale
    Then the sales UI should return to the Sales list
    And the sales UI test plant should have stock 10 and no sale

  # SRS 6.5.1 specifies the column heading "Plant", not "Plant name".
  @SM-UI-011 @positive @writes
  Scenario: Display sales columns and total price with latest sales first
    Given a sales UI test plant "Aloe Vera" with stock 10
    And the sales UI test plant has an admin sale of 3 units
    And an admin is signed in for sales UI
    When the admin opens the Sales list
    Then the sales list should show the required columns and descending sold dates
    And the sales UI test sale should show quantity 3 and total 75.00 with customer Admin
    And the most recent sales UI test sale should be the first row

  @SM-UI-012 @positive @writes
  Scenario: Search for Admin sales without case sensitivity
    Given a sales UI test plant "Aloe Vera" with stock 10
    And the sales UI test plant has an admin sale of 2 units
    And the sales UI test plant has a client purchase of 1 units
    And an admin is signed in for sales UI
    When the admin opens the Sales list
    And the admin searches sales for "ADMIN"
    Then the visible sales should belong only to "Admin"

  @SM-UI-013 @positive @writes
  Scenario: Filter the sales list by Client customer type
    Given a sales UI test plant "Aloe Vera" with stock 10
    And the sales UI test plant has a client purchase of 2 units
    And the sales UI test plant has an admin sale of 1 units
    And an admin is signed in for sales UI
    When the admin opens the Sales list
    And the admin filters sales by customer type "Client"
    Then the visible sales should belong only to "Client"

  # SRS v2.2 section 6.5.1 distinguishes UI validation from the API message.
  @SM-UI-014 @negative @writes
  Scenario: Reject a reversed sold date range
    Given a sales UI test plant "Aloe Vera" with stock 10
    And the sales UI test plant has an admin sale of 2 units
    And an admin is signed in for sales UI
    When the admin opens the Sales list
    And the admin enters sales dates from "2026-11-20" to "2026-11-10"
    Then the Sales list should display the SRS reversed-date validation message and keep its results

  @SM-UI-015 @positive @writes
  Scenario: Delete a sale after confirmation and restore stock
    Given a sales UI test plant "Aloe Vera" with stock 10
    And the sales UI test plant has an admin sale of 3 units
    And an admin is signed in for sales UI
    When the admin opens the Sales list
    And the admin finds and confirms deletion of the sales UI test sale
    Then the sales UI success message should be "Sale deleted successfully"
    And the deleted sales UI test sale should be absent
    And the Plants list should display stock 10 for the sales UI test plant

  # Update sheet: known leap-day error. Assert required behavior, not the defect.
  @SM-UI-016 @regression @knownDefect @writes
  Scenario: Display an empty result for 29 February 2024 without an error
    Given a sales UI test plant "Aloe Vera" with stock 10
    And the sales UI test plant has an admin sale of 2 units
    And an admin is signed in for sales UI
    When the admin opens the Sales list
    And the admin enters sales dates from "2024-02-29" to "2024-02-29"
    Then the leap day sales list should show No sales found without a server error
