@225048N @salesManagement @api
Feature: Admin Sales Management API

  # SRS 6.5.2 and 4.6
  @SM-API-001 @positive @writes
  Scenario: Create a sale within available stock
    Given a "Admin" role for sales API requests
    And a sales API test plant "Aloe Vera" with stock 10
    When I submit a sales API request with plant "fixture" and quantity "2"
    Then the sales API status should be 201
    And the sales API message should be "Sale completed successfully"
    And the created admin sale should contain quantity 2 at unit price 25.00 and total 50.00
    And the sales API test plant stock should be 8

  @SM-API-002 @boundary @writes
  Scenario: Sell the entire available stock
    Given a "Admin" role for sales API requests
    And a sales API test plant "Cactus" with stock 4
    When I submit a sales API request with plant "fixture" and quantity "4"
    Then the sales API status should be 201
    And the sales API message should be "Sale completed successfully"
    And the sales API test plant stock should be 0
    And the sales API test plant should not appear in the in-stock list

  @SM-API-003 @negative
  Scenario: Reject a request without plantId
    Given a "Admin" role for sales API requests
    When I submit a sales API request with plant "omitted" and quantity "2"
    Then the sales API status should be 400
    And the sales API message should be "Validation failed"
    And the sales API field "plantId" should report "Plant is required"

  @SM-API-004 @negative @writes
  Scenario: Reject a request without quantity
    Given a "Admin" role for sales API requests
    And a sales API test plant "Aloe Vera" with stock 10
    When I submit a sales API request with plant "fixture" and quantity "omitted"
    Then the sales API status should be 400
    And the sales API message should be "Validation failed"
    And the sales API field "quantity" should report "Quantity is required"
    And the sales API test plant stock should be 10
    And the sales API test plant should not have any sale

  @SM-API-005 @negative @boundary @writes
  Scenario: Reject zero quantity
    Given a "Admin" role for sales API requests
    And a sales API test plant "Aloe Vera" with stock 10
    When I submit a sales API request with plant "fixture" and quantity "0"
    Then the sales API status should be 400
    And the sales API message should be "Validation failed"
    And the sales API field "quantity" should report "Quantity must be greater than 0"
    And the sales API test plant stock should be 10
    And the sales API test plant should not have any sale

  @SM-API-006 @negative @writes
  Scenario: Reject decimal quantity
    Given a "Admin" role for sales API requests
    And a sales API test plant "Aloe Vera" with stock 10
    When I submit a sales API request with plant "fixture" and quantity "2.5"
    Then the sales API status should be 400
    And the sales API message should be "Validation failed"
    And the sales API field "quantity" should report "Quantity must be a whole number"
    And the sales API test plant stock should be 10
    And the sales API test plant should not have any sale

  @SM-API-007 @negative @boundary @writes
  Scenario: Reject quantity greater than stock
    Given a "Admin" role for sales API requests
    And a sales API test plant "Aloe Vera" with stock 10
    When I submit a sales API request with plant "fixture" and quantity "11"
    Then the sales API status should be 400
    And the sales API message should be "Validation failed"
    And the sales API field "quantity" should report "Only 10 items available in stock"
    And the sales API test plant stock should be 10
    And the sales API test plant should not have any sale

  # Workbook expects 404 but recorded 400 with errors.plantId.
  # Keep the original expected result for regression detection pending lecturer clarification.
  @SM-API-008 @negative @expectedDiscrepancy
  Scenario: Reject a sale for a nonexistent plant
    Given a "Admin" role for sales API requests
    When I submit a sales API request with plant "missing-id" and quantity "1"
    Then the sales API status should be 404
    And the sales API message should be "Plant not found"

  @SM-API-009 @negative @boundary @writes
  Scenario: Reject a sale when the plant is out of stock
    Given a "Admin" role for sales API requests
    And a sales API test plant "Bamboo" with stock 0
    When I submit a sales API request with plant "fixture" and quantity "1"
    Then the sales API status should be 409
    And the sales API message should be "This plant is out of stock"
    And the sales API test plant stock should be 0
    And the sales API test plant should not have any sale

  @SM-API-010 @negative @boundary
  Scenario: Reject page size 101
    Given a "Admin" role for sales API requests
    When I request the admin sales list with size 101
    Then the sales API status should be 400
    And the sales API message should be "Size must be between 1 and 100"

  @SM-API-011 @negative @security @writes
  Scenario: Reject request without authentication
    Given a "Guest" role for sales API requests
    And a sales API test plant "Aloe Vera" with stock 10
    When I submit a sales API request with plant "fixture" and quantity "1"
    Then the sales API status should be 401
    And the sales API message should be "Authentication required"
    And the sales API test plant stock should be 10
    And the sales API test plant should not have any sale

  @SM-API-012 @negative @security @writes
  Scenario: Reject request using a Client token
    Given a "Client" role for sales API requests
    And a sales API test plant "Aloe Vera" with stock 10
    When I submit a sales API request with plant "fixture" and quantity "1"
    Then the sales API status should be 403
    And the sales API message should be "You do not have permission to access this resource"
    And the sales API test plant stock should be 10
    And the sales API test plant should not have any sale

  @SM-API-013 @positive @writes
  Scenario: Find Admin sales using uppercase ADMIN
    Given a "Admin" role for sales API requests
    And a sales API test plant "Aloe Vera" with stock 10
    And the sales API test plant has an admin sale of 2 units
    And the sales API test plant has a client purchase of 1 units
    When I request the admin sales list searching for "ADMIN"
    Then the sales API status should be 200
    And the sales API message should be "Sales retrieved successfully"
    And all matching sales API records should be admin sales sorted newest first

  @SM-API-014 @negative
  Scenario: Reject a reversed sold date range
    Given a "Admin" role for sales API requests
    When I request the admin sales list from "2026-11-20" to "2026-11-10"
    Then the sales API status should be 400
    And the sales API message should be "soldFrom must be on or before soldTo"

  @SM-API-015 @positive @writes
  Scenario: Delete a sale and restore plant stock
    Given a "Admin" role for sales API requests
    And a sales API test plant "Aloe Vera" with stock 10
    And the sales API test plant has an admin sale of 2 units
    And the sales API test plant stock should be 8
    When I delete the prepared sale through the sales API
    Then the sales API status should be 200
    And the sales API message should be "Sale deleted successfully"
    And the deleted sales API response should not contain data
    And the sales API test plant stock should be 10
    And the sales API test plant should not have any sale

  # Update sheet: known leap-year filtering defect (expected 200, observed 500)
  @SM-API-016 @regression @knownDefect
  Scenario Outline: Accept 29 February of a leap year
    Given a "Admin" role for sales API requests
    When I request the admin sales list from "<from>" to "<to>"
    Then the sales API status should be 200
    And the sales API message should be "Sales retrieved successfully"
    And the sales API should return a valid paginated list

    Examples:
      | from       | to         |
      | 2024-02-29 | 2024-02-29 |
      | 2024-02-29 | omitted    |
      | omitted    | 2024-02-29 |

  @SM-API-017 @negative @boundary
  Scenario: Reject 29 February of a non-leap year
    Given a "Admin" role for sales API requests
    When I request the admin sales list from "2024-02-29" to "2026-02-29"
    Then the sales API status should be 400
    And the sales API message should be "Invalid value for parameter 'soldTo'"
