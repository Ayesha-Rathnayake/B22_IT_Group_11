@225094B @plantManagement @api
Feature: Admin Plant Management API

  # SRS 4.6, 6.4.2
  @PM-API-001 @positive
  Scenario: Admin successfully creates a plant with valid data
    Given an authenticated admin for plant management
    When the admin creates a unique plant with category 4, price 12.50 and quantity 10
    Then the admin plant creation status code should be 201
    And the admin plant creation message should be "Plant created successfully"
    And the created plant details should match the submitted data

  # SRS 4.3, 4.6, 6.4.2
  @PM-API-002 @negative
  Scenario: Reject plant creation when the name is empty
    Given an authenticated admin for plant management
    When the admin submits a plant with an empty name
    Then the admin plant creation status code should be 400
    And the admin plant validation error for "name" should be "Plant name is required"

  # SRS 4.3, 4.6, 6.4.2
  @PM-API-003 @negative @boundary
  Scenario: Reject plant creation when the price exceeds the maximum
    Given an authenticated admin for plant management
    When the admin creates a unique plant with category 4, price 10000.01 and quantity 5
    Then the admin plant creation status code should be 400
    And the admin plant validation error for "price" should be "Price cannot exceed 10000.00"

  # SRS 4.3, 4.6, 6.4.2
  @PM-API-004 @negative
  Scenario: Reject plant creation when the quantity is negative
    Given an authenticated admin for plant management
    When the admin creates a unique plant with category 4, price 10 and quantity -1
    Then the admin plant creation status code should be 400
    And the admin plant validation error for "quantity" should be "Quantity cannot be negative"

  # SRS 4.3, 4.7, 6.4.2
  @PM-API-005 @negative
  Scenario: Reject plant creation using a main category
    Given an authenticated admin for plant management
    When the admin creates a unique plant with category 1, price 10 and quantity 5
    Then the admin plant creation status code should be 400
    And the admin plant validation error for "categoryId" should be "Category must be a sub-category"

    # SRS 4.6, 4.7, 6.4.2
    @PM-API-006 @negative
    Scenario: Reject duplicate plant names regardless of letter case
      Given an authenticated admin for plant management
      And the admin has created a plant for duplicate name testing
      When the admin attempts to create the same plant name in uppercase
      Then the admin plant creation status code should be 409
      And the admin plant validation error for "name" should be "Plant name already exists"

  # SRS 4.2, 4.6
  @PM-API-007 @negative
  Scenario: Guest cannot retrieve the admin plant list
    Given a "Guest" role for admin plant API requests
    When the user requests the admin plant list
    Then the admin plant API status code should be 401
    And the admin plant API message should be "Authentication required"

  # SRS 4.2, 4.6
  @PM-API-008 @negative
  Scenario: Client cannot retrieve the admin plant list
    Given a "Client" role for admin plant API requests
    When the user requests the admin plant list
    Then the admin plant API status code should be 403
    And the admin plant API message should be "You do not have permission to access this resource"

  # SRS 4.8, 6.4.1
  @PM-API-009 @positive @regression
  Scenario: Admin retrieves all plant records correctly across paginated responses
    Given an authenticated admin for plant management
    When the admin retrieves the complete plant list and every page of size 10
    Then all plant records should appear exactly once across the paginated responses

  # SRS 4.8, 6.4.1
  @PM-API-010 @positive
  Scenario: Admin searches for plants regardless of letter case
    Given an authenticated admin for plant management
    When the admin searches for plants using "SNAKE"
    Then the admin plant API status code should be 200
    And the plant search should return only "Snake Plant"

  # SRS 4.6, 6.4.2
  @PM-API-011 @negative
  Scenario: Admin cannot retrieve a nonexistent plant
    Given an authenticated admin for plant management
    When the admin requests plant ID 999999
    Then the admin plant API status code should be 404
    And the admin plant API message should be "Plant not found"

  # SRS 4.6, 6.4.1, 6.4.2
  @PM-API-012 @positive
  Scenario: Admin successfully updates a plant with valid data
    Given an authenticated admin for plant management
    And the admin has created a plant for modification testing
    When the admin updates the test plant with price 15.75 and quantity 3
    Then the admin plant API status code should be 200
    And the admin plant update message should be "Plant updated successfully"
    And the updated plant details should match the submitted data

  # SRS 4.6, 6.4.1
  @PM-API-013 @positive
  Scenario: Admin successfully deletes a plant without sales records
    Given an authenticated admin for plant management
    And the admin has created a plant for modification testing
    When the admin deletes the test plant
    Then the admin plant API status code should be 200
    And the admin plant deletion message should be "Plant deleted successfully"
    And the deleted plant should no longer exist

  # SRS 4.6, 6.4.1
  @PM-API-014 @negative
  Scenario: Admin cannot delete a plant with existing sales records
    Given an authenticated admin for plant management
    And the existing sold plant has ID 14
    When the admin attempts to delete the existing sold plant
    Then the admin plant API status code should be 409
    And the admin plant API message should be "Plant cannot be deleted because it has sales records."
    And the existing sold plant should remain available

  # SRS 4.8, 6.4.1
    @PM-API-015 @negative
    Scenario: Filtering plants by a nonexistent category returns an empty list
      Given an authenticated admin for plant management
      When the admin filters plants using category ID 9999
      Then the admin plant API status code should be 200
      And the filtered plant list should be empty

  # SRS 4.3, 4.6, 6.4.2
  @PM-API-016 @negative @boundary @regression
  Scenario: Reject plant creation when price is zero
    Given an authenticated admin for plant management
    When the admin creates a unique plant with category 4, price 0 and quantity 76
    Then the admin plant creation status code should be 400
    And the admin plant validation error for "price" should be "Price must be greater than 0"