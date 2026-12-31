@224157N @clientRegistration @ui
Feature: Client Registration UI

  @REG-UI-001 @positive @smoke
  Scenario: Verify registration form displays all required fields
    Given a guest opens the client registration page
    Then the client registration form should be displayed
    And all five client registration fields should be displayed

  @REG-UI-002 @positive
  Scenario: Successfully register a new client with valid data
    Given a guest opens the client registration page
    And valid unique client registration details are prepared
    When the guest fills and submits the client registration form
    Then the client should be redirected to "/client/login"
    And the registration success message should be "Registration successful. Please log in."
    And the newly registered client should not be automatically logged in

  @REG-UI-003 @negative
  Scenario: Reject registration when Full Name is empty
    Given a guest opens the client registration page
    And valid unique client registration details are prepared
    And the client registration UI field "fullName" is ""
    When the guest fills and submits the client registration form
    Then the client registration UI error for "fullName" should be "Full name is required"
    And the client should remain on the registration page
    And no new client account should be created

  @REG-UI-004 @negative @boundary
  Scenario: Reject registration with a seven-character password
    Given a guest opens the client registration page
    And valid unique client registration details are prepared
    And the client registration UI field "password" is "Abc1234"
    And the client registration UI field "confirmPassword" is "Abc1234"
    When the guest fills and submits the client registration form
    Then the client registration UI error for "password" should be "Password must be between 8 and 20 characters"
    And the client should remain on the registration page
    And no new client account should be created

  @REG-UI-005 @negative
  Scenario: Reject registration when username contains a hyphen
    Given a guest opens the client registration page
    And valid unique client registration details are prepared
    And the client registration UI field "username" is "sunil-02"
    When the guest fills and submits the client registration form
    Then the client registration UI error for "username" should be "Username can only contain letters, numbers and underscores"
    And the client should remain on the registration page
    And no new client account should be created

  @REG-UI-006 @negative
  Scenario: Reject registration when Confirm Password is empty
    Given a guest opens the client registration page
    And valid unique client registration details are prepared
    And the client registration UI field "confirmPassword" is ""
    When the guest fills and submits the client registration form
    Then the client registration UI error for "confirmPassword" should be "Please confirm your password"
    And the client should remain on the registration page
    And no new client account should be created

  @REG-UI-007 @negative
  Scenario: Reject duplicate email regardless of letter case
    Given an existing client account with a lowercase email is prepared
    And a guest opens the client registration page
    And valid unique client registration details are prepared
    And the client registration email is changed to the existing email in uppercase
    When the guest fills and submits the client registration form
    Then the client registration UI error for "email" should be "Email is already registered"
    And the client should remain on the registration page
    And no new client account should be created

  @REG-UI-008 @positive
  Scenario: Redirect an authenticated client from registration to Plant Catalog
    Given an authenticated client is logged in through the UI
    When the authenticated client opens the registration page
    Then the client should be redirected to "/client/plants"
    And the client registration form should not be displayed