@224157N @clientRegistration @api
Feature: Client registration API

  @REG-API-001 @positive @boundary
  Scenario: Successful registration with minimum username length
    Given a valid client registration request
    And the registration username has exactly 4 characters
    When the guest submits the registration request
    Then the registration response status should be 201
    And the registration response message should be "Registration successful. Please log in."

  @REG-API-002 @negative @boundary
  Scenario: Reject registration with a three-character username
    Given a valid client registration request
    And the registration field "username" is "abc"
    When the guest submits the registration request
    Then the registration response status should be 400
    And the registration error for "username" should be "Username must be between 4 and 20 characters"

  @REG-API-003 @negative
  Scenario: Reject registration when password has no uppercase letter
    Given a valid client registration request
    And the registration field "password" is "secret@123"
    And the registration field "confirmPassword" is "secret@123"
    When the guest submits the registration request
    Then the registration response status should be 400
    And the registration error for "password" should be "Password must contain at least one uppercase letter, one lowercase letter and one number"

  @REG-API-004 @negative
  Scenario: Reject registration when passwords do not match
    Given a valid client registration request
    And the registration field "password" is "Secret@123"
    And the registration field "confirmPassword" is "Secret@124"
    When the guest submits the registration request
    Then the registration response status should be 400
    And the registration error for "confirmPassword" should be "Passwords do not match"

  @REG-API-005 @negative
  Scenario: Reject registration when email has no at symbol
    Given a valid client registration request
    And the registration field "email" is "nimal.silva05example.com"
    When the guest submits the registration request
    Then the registration response status should be 400
    And the registration error for "email" should be "Please enter a valid email address"

  @REG-API-006 @negative
  Scenario: Reject duplicate username regardless of letter case
    Given an existing registered client with a lowercase username
    And a registration request using the existing username in uppercase
    When the guest submits the registration request
    Then the registration response status should be 409
    And the registration error for "username" should be "Username is already taken"

  @REG-API-007 @negative @security
  Scenario: Prevent unauthorized Admin account creation
    Given a valid client registration request
    And the registration field "role" is "ADMIN"
    When the guest submits the registration request
    Then the registration response status should be 201
    And the registration response message should be "Registration successful. Please log in."
    And the registered account should have the CLIENT role