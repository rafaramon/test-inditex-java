Feature: Error handling of the prices API

  Background:
    * url baseUrl
    * path 'api/v1/prices'

  Scenario: No price applies to the product at the given date
    Given header Authorization = 'Bearer ' + apiKey
    And params { applicationDate: '2019-01-01T00:00:00', productId: 35455, brandId: 1 }
    When method get
    Then status 404
    And match response contains { status: 404, title: 'Not Found' }

  Scenario: Unknown brand
    Given header Authorization = 'Bearer ' + apiKey
    And params { applicationDate: '2020-06-14T10:00:00', productId: 35455, brandId: 2 }
    When method get
    Then status 404

  Scenario: Malformed application date
    Given header Authorization = 'Bearer ' + apiKey
    And params { applicationDate: '2020-06-14', productId: 35455, brandId: 1 }
    When method get
    Then status 400
    And match response contains { status: 400, title: 'Bad Request' }

  Scenario: Missing product identifier
    Given header Authorization = 'Bearer ' + apiKey
    And params { applicationDate: '2020-06-14T10:00:00', brandId: 1 }
    When method get
    Then status 400

  Scenario: Missing api-key
    Given params { applicationDate: '2020-06-14T10:00:00', productId: 35455, brandId: 1 }
    When method get
    Then status 401

  Scenario: Expired api-key
    Given header Authorization = 'Bearer ' + expiredApiKey
    And params { applicationDate: '2020-06-14T10:00:00', productId: 35455, brandId: 1 }
    When method get
    Then status 401
