@224140G @ui @user-management
Feature: Admin User Management UI

  Background:
    Given the admin is signed in for user management UI

  @UM-UI-001
  Scenario: UM-UI-001 - Verify only Client accounts are displayed with all required details
    When the admin opens the User Management page
    Then only the Client account "user" should be displayed
    And all required user table columns should be displayed
    And the Client account details should be displayed correctly

  @UM-UI-002
  Scenario: UM-UI-002 - Verify pagination displays a maximum of 10 Client users per page
    Given exactly 11 Client accounts exist for pagination testing
    When the admin opens the User Management page
    Then the first page should display 10 Client users
    When the admin navigates to the next user page
    Then the second page should display 1 Client user
    When the admin navigates to the previous user page
    Then the first page should display 10 Client users

  @UM-UI-003 @batch224140G
  Scenario: UM-UI-003 - Search by partial username case-insensitively
    Given the 224140G fixture "UM-UI-003" is prepared
    When the 224140G admin opens Users
    And the 224140G admin searches for "UsE"
    Then the 224140G displayed usernames are "user"
    When the 224140G admin clears the search
    Then the 224140G displayed usernames are "user,customer01"

  @UM-UI-004 @batch224140G
  Scenario: UM-UI-004 - Search by partial email case-insensitively
    Given the 224140G fixture "UM-UI-004" is prepared
    When the 224140G admin opens Users
    And the 224140G admin searches for "QATRAINING"
    Then the 224140G displayed usernames are "user"
    And the 224140G displayed email of "user" is "user@qatraining.local"
    When the 224140G admin clears the search
    Then the 224140G displayed usernames are "user,customer01"

  @UM-UI-005 @batch224140G
  Scenario: UM-UI-005 - Search with no matching users
    Given the 224140G fixture "UM-UI-005" is prepared
    When the 224140G admin opens Users
    And the 224140G admin searches for "zzzz999"
    Then the 224140G user list is empty with message "No users found"
    When the 224140G admin clears the search
    Then the 224140G displayed usernames are "user"

  @UM-UI-006 @batch224140G
  Scenario: UM-UI-006 - Filter active Client accounts
    Given the 224140G fixture "UM-UI-006" is prepared
    When the 224140G admin opens Users
    And the 224140G admin filters status "ACTIVE"
    Then the 224140G displayed usernames are "user"
    And the 224140G account "user" is "Active" with badge "success" and action "deactivate"
    When the 224140G admin filters status "ALL"
    Then the 224140G displayed usernames are "user,customer01"

  @UM-UI-007 @batch224140G
  Scenario: UM-UI-007 - Filter inactive Client accounts
    Given the 224140G fixture "UM-UI-007" is prepared
    When the 224140G admin opens Users
    And the 224140G admin filters status "INACTIVE"
    Then the 224140G displayed usernames are "customer01"
    And the 224140G account "customer01" is "Inactive" with badge "secondary" and action "activate"
    When the 224140G admin filters status "ALL"
    Then the 224140G displayed usernames are "user,customer01"

  @UM-UI-008 @batch224140G
  Scenario: UM-UI-008 - Sort Client accounts by username ascending and descending
    Given the 224140G fixture "UM-UI-008" is prepared
    When the 224140G admin opens Users
    And the 224140G admin sorts username "ascending"
    Then the 224140G username order is "alice,bobby,charlie"
    When the 224140G admin sorts username "descending"
    Then the 224140G username order is "charlie,bobby,alice"

  @UM-UI-009 @batch224140G
  Scenario: UM-UI-009 - Default registered date descending sort
    Given the 224140G fixture "UM-UI-009" is prepared
    When the 224140G admin opens Users
    Then the 224140G registered date default order is correct

  @UM-UI-010 @batch224140G
  Scenario: UM-UI-010 - Confirm deactivation of an active Client
    Given the 224140G fixture "UM-UI-010" is prepared
    When the 224140G admin opens Users
    Then the 224140G account "user" is "Active" with badge "success" and action "deactivate"
    When the 224140G admin requests deactivation of "user"
    Then the 224140G confirmation message is "Are you sure you want to deactivate user?"
    When the 224140G admin confirms deactivation
    Then the 224140G success message is "User deactivated successfully."
    And the 224140G account "user" is "Inactive" with badge "secondary" and action "activate"

  @UM-UI-011 @batch224140G
  Scenario: UM-UI-011 - Cancel deactivation without changing Client status
    Given the 224140G fixture "UM-UI-011" is prepared
    When the 224140G admin opens Users
    Then the 224140G account "user" is "Active" with badge "success" and action "deactivate"
    When the 224140G admin requests deactivation of "user"
    Then the 224140G confirmation message is "Are you sure you want to deactivate user?"
    When the 224140G admin cancels deactivation
    Then the 224140G account "user" is "Active" with badge "success" and action "deactivate"
    And the 224140G cancelled account details remain unchanged

  @UM-UI-012 @batch224140G
  Scenario: UM-UI-012 - Activate inactive Client without confirmation
    Given the 224140G fixture "UM-UI-012" is prepared
    When the 224140G admin opens Users
    Then the 224140G account "user" is "Inactive" with badge "secondary" and action "activate"
    When the 224140G admin activates "user"
    Then the 224140G success message is "User activated successfully."
    And the 224140G account "user" is "Active" with badge "success" and action "deactivate"
    And the 224140G confirmation dialog is not displayed