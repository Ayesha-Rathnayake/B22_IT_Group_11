@224140G @api @user-management
Feature: Admin User Management API

  Background:
    Given the admin is authenticated for user management API

  @UM-API-001
  Scenario: UM-API-001 - Retrieve client user list using default parameters
    When the admin requests the user list with default parameters
    Then the user management response status should be 200
    And the default client user list should be returned correctly

  @UM-API-002
  Scenario: UM-API-002 - Search client accounts using partial username
    When the admin searches the user list using "UsE"
    Then the user management response status should be 200
    And the user search should return username "user"

  @UM-API-003
  Scenario: UM-API-003 - Search client accounts using partial email
    When the admin searches the user list using "QATRAINING"
    Then the user management response status should be 200
    And the user search should return email "user@qatraining.local"

  @UM-API-004
  Scenario: UM-API-004 - Search with no matching client accounts
    When the admin searches the user list using "zzzz999"
    Then the user management response status should be 200
    And the user search result should be empty

  @UM-API-005
  Scenario: UM-API-005 - Retrieve only active client accounts
    When the admin filters the user list by status "ACTIVE"
    Then the user management response status should be 200
    And only the active client account "user" should be returned

  @UM-API-006
  Scenario: UM-API-006 - Filter inactive accounts when none exist
    When the admin filters the user list by status "INACTIVE"
    Then the user management response status should be 200
    And the user search result should be empty

  @UM-API-007
  Scenario: UM-API-007 - Retrieve users with minimum valid page size
    When the admin requests the user list with page size 1
    Then the user management response status should be 200
    And the minimum page size response should be correct

  @UM-API-008
  Scenario: UM-API-008 - Reject page size zero
    When the admin requests the user list with page size 0
    Then the user management response status should be 400
    And the page size validation error should be "Size must be between 1 and 100"

  @UM-API-009
  Scenario: UM-API-009 - Reject page size above maximum limit
    When the admin requests the user list with page size 101
    Then the user management response status should be 400
    And the page size validation error should be "Size must be between 1 and 100"

  @UM-API-010
  Scenario: UM-API-010 - Successfully deactivate an active client account
    Given client account 2 has status "ACTIVE"
    When the admin deactivates client account 2
    Then the user management response status should be 200
    And the user status update should be successful with message "User deactivated successfully."
    And client account 2 should have updated status "INACTIVE"

  @UM-API-011
  Scenario: UM-API-011 - Successfully activate an inactive client account
    Given client account 2 has status "INACTIVE"
    When the admin activates client account 2
    Then the user management response status should be 200
    And the user status update should be successful with message "User activated successfully."
    And client account 2 should have updated status "ACTIVE"

  @UM-API-013
  Scenario: UM-API-013 - Reject deactivation of nonexistent user
    When the admin deactivates client account 99999
    Then the user management response status should be 404
    And the user management error message should be "User not found"

  @UM-API-016
  Scenario: UM-API-016 - Reject inactive client token accessing Admin APIs
    Given client account 2 has status "ACTIVE"
    And the active client obtains an authentication token
    When the admin deactivates client account 2
    Then the user management response status should be 200
    And client account 2 should have updated status "INACTIVE"
    When the inactive client requests the admin user list using the previous token
    Then the inactive client should be denied access to the admin user list