package com.inditex.prices.infrastructure.rest;

import com.inditex.prices.application.price.ApplicablePriceFinder;
import com.inditex.prices.domain.price.Price;
import com.inditex.prices.domain.price.valueobject.BrandId;
import com.inditex.prices.domain.price.valueobject.ProductId;
import com.inditex.prices.infrastructure.rest.dto.PriceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/prices")
class PriceController {

    private final ApplicablePriceFinder applicablePriceFinder;

    PriceController(ApplicablePriceFinder applicablePriceFinder) {
        this.applicablePriceFinder = applicablePriceFinder;
    }

    @GetMapping
    @Operation(summary = "Get the price list with the highest priority that applies to the product of the brand at the given date")
    @ApiResponse(responseCode = "200", description = "Applicable price found")
    @ApiResponse(responseCode = "400", description = "Missing or invalid parameters",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired api-key", content = @Content)
    @ApiResponse(responseCode = "404", description = "No price applies to the product of the brand at the given date",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<PriceResponse> getApplicablePrice(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime applicationDate,
            @RequestParam @Min(1) long productId,
            @RequestParam @Min(1) long brandId) {
        Price price = applicablePriceFinder.find(new BrandId(brandId), new ProductId(productId), applicationDate);
        return ResponseEntity.ok(PriceResponse.fromPrice(price));
    }
}
