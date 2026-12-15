Feature: Applicable price of a brand product at a given date

  Background:
    * url baseUrl
    * path 'api/v1/prices'
    * header Authorization = 'Bearer ' + apiKey

  Scenario Outline: <name>
    Given params { applicationDate: '<applicationDate>', productId: 35455, brandId: 1 }
    When method get
    Then status 200
    And match response ==
      """
      {
        productId: 35455,
        brandId: 1,
        priceList: <priceList>,
        startDate: '<startDate>',
        endDate: '<endDate>',
        price: <price>,
        currency: 'EUR'
      }
      """

    Examples:
      | name                                 | applicationDate     | priceList | startDate           | endDate             | price |
      | Test 1: request at 10:00 on the 14th | 2020-06-14T10:00:00 | 1         | 2020-06-14T00:00:00 | 2020-12-31T23:59:59 | 35.50 |
      | Test 2: request at 16:00 on the 14th | 2020-06-14T16:00:00 | 2         | 2020-06-14T15:00:00 | 2020-06-14T18:30:00 | 25.45 |
      | Test 3: request at 21:00 on the 14th | 2020-06-14T21:00:00 | 1         | 2020-06-14T00:00:00 | 2020-12-31T23:59:59 | 35.50 |
      | Test 4: request at 10:00 on the 15th | 2020-06-15T10:00:00 | 3         | 2020-06-15T00:00:00 | 2020-06-15T11:00:00 | 30.50 |
      | Test 5: request at 21:00 on the 16th | 2020-06-16T21:00:00 | 4         | 2020-06-15T16:00:00 | 2020-12-31T23:59:59 | 38.95 |
