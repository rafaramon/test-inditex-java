package com.inditex.prices.infrastructure.rest;

import static com.inditex.prices.domain.PriceMother.PRODUCT;
import static com.inditex.prices.domain.PriceMother.ZARA;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.inditex.prices.application.price.ApplicablePriceFinder;
import com.inditex.prices.domain.PriceMother;
import com.inditex.prices.domain.price.exception.PriceNotFoundException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@WebMvcTest(PriceController.class)
class PriceControllerTest {

    private static final String PRICES_PATH = "/api/v1/prices";
    private static final LocalDateTime APPLICATION_DATE = LocalDateTime.of(2020, 6, 14, 16, 0);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApplicablePriceFinder applicablePriceFinder;

    @Test
    void returnsTheApplicablePrice() throws Exception {
        when(applicablePriceFinder.find(ZARA, PRODUCT, APPLICATION_DATE)).thenReturn(PriceMother.afternoonPromotion());

        mockMvc.perform(authenticated(get(PRICES_PATH)
                        .param("applicationDate", "2020-06-14T16:00:00")
                        .param("productId", "35455")
                        .param("brandId", "1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(35455))
                .andExpect(jsonPath("$.brandId").value(1))
                .andExpect(jsonPath("$.priceList").value(2))
                .andExpect(jsonPath("$.startDate").value("2020-06-14T15:00:00"))
                .andExpect(jsonPath("$.endDate").value("2020-06-14T18:30:00"))
                .andExpect(jsonPath("$.price").value(25.45))
                .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @Test
    void returnsNotFoundWhenNoPriceApplies() throws Exception {
        when(applicablePriceFinder.find(ZARA, PRODUCT, APPLICATION_DATE))
                .thenThrow(new PriceNotFoundException(ZARA, PRODUCT, APPLICATION_DATE));

        mockMvc.perform(authenticated(get(PRICES_PATH)
                        .param("applicationDate", "2020-06-14T16:00:00")
                        .param("productId", "35455")
                        .param("brandId", "1")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("No price found for brand 1, product 35455 at 2020-06-14T16:00"));
    }

    @Test
    void returnsBadRequestWhenAParameterIsMissing() throws Exception {
        mockMvc.perform(authenticated(get(PRICES_PATH)
                        .param("applicationDate", "2020-06-14T16:00:00")
                        .param("productId", "35455")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Required parameter 'brandId' is not present."));
    }

    @Test
    void returnsBadRequestWhenTheDateIsMalformed() throws Exception {
        mockMvc.perform(authenticated(get(PRICES_PATH)
                        .param("applicationDate", "14/06/2020")
                        .param("productId", "35455")
                        .param("brandId", "1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Failed to convert 'applicationDate' with value: '14/06/2020'"));
    }

    @Test
    void returnsBadRequestWhenAnIdentifierIsNotPositive() throws Exception {
        mockMvc.perform(authenticated(get(PRICES_PATH)
                        .param("applicationDate", "2020-06-14T16:00:00")
                        .param("productId", "0")
                        .param("brandId", "1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("productId: must be greater than or equal to 1"));
    }

    private static MockHttpServletRequestBuilder authenticated(MockHttpServletRequestBuilder request) {
        return request.with(jwt());
    }
}
