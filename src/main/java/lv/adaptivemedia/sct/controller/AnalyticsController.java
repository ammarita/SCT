package lv.adaptivemedia.sct.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lv.adaptivemedia.sct.dto.CommissionResponse;
import lv.adaptivemedia.sct.dto.ConversionRateResponse;
import lv.adaptivemedia.sct.dto.ProductConversionResponse;
import lv.adaptivemedia.sct.service.ConversionAnalyticsService;
import lv.adaptivemedia.sct.utils.ValidationUtils;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Analytics", description = "Conversion analytics and reporting endpoints")
public class AnalyticsController {

    private final ConversionAnalyticsService analyticsService;
    private final ValidationUtils validation;

    @Operation(
            summary = "Get conversion rate for a landing page",
            description = "Returns the conversion rate (purchases/visits) for a specific landing page within a date range. " +
                    "Landing page codes: ABB (Budget Products), TBS (Best Products), EKW (Premium Products)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved conversion rate",
                    content = @Content(schema = @Schema(implementation = ConversionRateResponse.class))
            ),
            @ApiResponse(responseCode = "400", description = "Invalid parameters provided"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/conversion-rate")
    public ResponseEntity<ConversionRateResponse> getConversionRate(
            @Parameter(description = "Landing page code (ABB, TBS, or EKW)", required = true, example = "ABB")
            @RequestParam @NotBlank String landingPageCode,

            @Parameter(description = "Start date (yyyy-MM-dd)", required = true, example = "2025-11-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

            @Parameter(description = "End date (yyyy-MM-dd)", required = true, example = "2025-11-30")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        validation.validateDateRange(startDate, endDate);
        validation.validateLandingPageCode(landingPageCode);

        log.info("GET /api/analytics/conversion-rate - landingPageCode: {}, startDate: {}, endDate: {}",
                landingPageCode, startDate, endDate);

        // Convert LocalDate to LocalDateTime (start of day and end of day)
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        ConversionRateResponse response = analyticsService.getConversionRate(
                landingPageCode, startDateTime, endDateTime);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Get total commission for a landing page",
            description = "Returns the total commission amount earned from purchases on a specific landing page within a date range"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved total commission",
                    content = @Content(schema = @Schema(implementation = CommissionResponse.class))
            ),
            @ApiResponse(responseCode = "400", description = "Invalid parameters provided"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/commission")
    public ResponseEntity<CommissionResponse> getTotalCommission(
            @Parameter(description = "Landing page code (ABB, TBS, or EKW)", required = true, example = "TBS")
            @RequestParam @NotBlank String landingPageCode,

            @Parameter(description = "Start date (yyyy-MM-dd)", required = true, example = "2025-11-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

            @Parameter(description = "End date (yyyy-MM-dd)", required = true, example = "2025-11-30")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        validation.validateDateRange(startDate, endDate);
        validation.validateLandingPageCode(landingPageCode);

        log.info("GET /api/analytics/commission - landingPageCode: {}, startDate: {}, endDate: {}",
                landingPageCode, startDate, endDate);

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        CommissionResponse response = analyticsService.getTotalCommission(
                landingPageCode, startDateTime, endDateTime);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Get conversion rates for all products",
            description = "Returns conversion rates for all products that had visits or purchases within the specified date range. " +
                    "Each product includes visit count, purchase count, and calculated conversion rate."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved product conversions",
                    content = @Content(schema = @Schema(implementation = ProductConversionResponse.class))
            ),
            @ApiResponse(responseCode = "400", description = "Invalid date parameters"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/product-conversions")
    public ResponseEntity<ProductConversionResponse> getProductConversions(
            @Parameter(description = "Start date (yyyy-MM-dd)", required = true, example = "2025-11-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

            @Parameter(description = "End date (yyyy-MM-dd)", required = true, example = "2025-11-30")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        validation.validateDateRange(startDate, endDate);

        log.info("GET /api/analytics/product-conversions - startDate: {}, endDate: {}", startDate, endDate);

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        ProductConversionResponse response = analyticsService.getProductConversions(startDateTime, endDateTime);

        return ResponseEntity.ok(response);
    }
}