@225094B @plantManagement @ui
Feature: Admin Plant Management UI

  # SRS 6.4.1
  @PM-UI-001 @positive
  Scenario: Admin can see the Low badge for a plant with quantity 4
    Given an admin plant exists with quantity 4 for UI testing
    And the admin is signed in for plant management UI
    When the admin opens and searches the plant list for the UI test plant
    Then the UI test plant should display a Low badge beside quantity 4


  # SRS 4.8, 6.4.1
  @PM-UI-002 @pagination
  Scenario: Admin can view all plant records across paginated pages
    Given the admin is signed in for plant management UI
    When the admin navigates through all pages of the plant list
    Then the plant list should display all records without skipping or duplicating plants


  # SRS 4.8, 6.4.1
  @PM-UI-003 @positive
  Scenario: Admin can search plants regardless of letter case
    Given the admin is signed in for plant management UI
    When the admin searches the plant list using "SNAKE"
    Then only the plant "Snake Plant" should be displayed


  # SRS 4.8, 6.4.1
  @PM-UI-004 @negative
  Scenario: Admin sees an empty result when searching for a nonexistent plant
    Given the admin is signed in for plant management UI
    When the admin searches the plant list using "NonexistentPlantXYZ"
    Then no matching plants should be displayed


  # SRS 4.8, 6.4.1
  @PM-UI-005 @positive
  Scenario: Admin can filter plants using a main category
    Given the admin is signed in for plant management UI
    When the admin filters the plant list by main category "Indoor"
    Then all displayed plants should belong to main category "Indoor"


  # SRS 4.8, 6.4.1
  @PM-UI-006 @positive
  Scenario: Admin can sort plants by price in ascending order
    Given the admin is signed in for plant management UI
    When the admin sorts the plant list by price in ascending order
    Then plant prices should be displayed in ascending order


  # SRS 4.7, 6.4.2
  @PM-UI-007 @positive
  Scenario: Admin can select only subcategories when adding a plant
    Given the admin is signed in for plant management UI
    When the admin opens the Add Plant form to verify categories
    Then only subcategories should be available in the plant category dropdown


  # SRS 4.6, 6.4.2
  @PM-UI-008 @positive
  Scenario: Admin can create a plant using valid details
    Given the admin is signed in for plant management UI
    When the admin submits the Add Plant form with "unique" name, category 4, price "12.50" and quantity "10"
    Then the new plant should be created successfully through the UI


  # SRS 4.3, 6.4.2
  @PM-UI-009 @negative @boundary
  Scenario: Admin cannot create a plant with a name shorter than three characters
    Given the admin is signed in for plant management UI
    When the admin submits the Add Plant form with "short" name, category 4, price "12.50" and quantity "10"
    Then the Add Plant form should reject the submission with error for "name" as "Plant name must be between 3 and 25 characters"


  # SRS 4.6, 4.7, 6.4.2
  @PM-UI-010 @negative
  Scenario: Admin cannot create a plant using a duplicate name
    Given an admin plant exists with quantity 10 for UI testing
    And the admin is signed in for plant management UI
    When the admin submits the Add Plant form with "duplicate" name, category 4, price "12.50" and quantity "10"
    Then the Add Plant form should reject the submission with error for "name" as "Plant name already exists"


  # SRS 4.3, 6.4.2
  @PM-UI-011 @negative @boundary
  Scenario: Admin cannot create a plant with a price above the maximum
    Given the admin is signed in for plant management UI
    When the admin submits the Add Plant form with "unique" name, category 4, price "10000.01" and quantity "10"
    Then the Add Plant form should reject the submission with error for "price" as "Price cannot exceed 10000.00"


  # SRS 4.3, 6.4.2
  @PM-UI-012 @negative
  Scenario: Admin cannot create a plant with negative quantity
    Given the admin is signed in for plant management UI
    When the admin submits the Add Plant form with "unique" name, category 4, price "12.50" and quantity "-1"
    Then the Add Plant form should reject the submission with error for "quantity" as "Quantity cannot be negative"


  # SRS 4.6, 6.4.1, 6.4.2
  @PM-UI-013 @positive
  Scenario: Admin can update a plant using valid details
    Given an admin plant exists with quantity 10 for UI testing
    And the admin is signed in for plant management UI
    When the admin updates the UI test plant with price "15.75" and quantity "3"
    Then the plant should be updated successfully through the UI


  # SRS 4.6, 6.4.1
  @PM-UI-014 @positive
  Scenario: Admin can delete a plant without sales records
    Given an admin plant exists with quantity 10 for UI testing
    And the admin is signed in for plant management UI
    When the admin deletes the UI test plant through the plant list
    Then the plant should be deleted successfully through the UI


  # SRS 4.6, 6.4.1
  @PM-UI-015 @negative
  Scenario: Admin cannot delete a plant with existing sales records
    Given the admin is signed in for plant management UI
    And the existing UI sold plant has ID 14
    When the admin attempts to delete the sold plant through the UI
    Then deletion of the sold plant should be rejected


  # SRS 4.3, 4.6, 6.4.2
  @PM-UI-016 @negative @boundary
  Scenario: Admin cannot create a plant with zero price
    Given the admin is signed in for plant management UI
    When the admin submits the Add Plant form with "unique" name, category 4, price "0" and quantity "10"
    Then the Add Plant form should reject the submission with error for "price" as "Price must be greater than 0"


  # SRS 6.4.1
  @PM-UI-017 @boundary
  Scenario: Admin should not see the Low badge for a plant with quantity 5
    Given an admin plant exists with quantity 5 for UI testing
    And the admin is signed in for plant management UI
    When the admin opens and searches the plant list for the UI test plant
    Then the UI test plant should not display a Low badge beside quantity 5