package cz.mendelu.ea.domain.analytics;

import cz.mendelu.ea.config.RateLimitingService;
import cz.mendelu.ea.utils.exceptions.RateLimitException;
import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("analytics")
@Validated
@Tag(name = "Analytics", description = "Business analytics endpoints")
@SecurityRequirement(name = "bearerAuth")
public class AnalyticsController {

  private final AnalyticsService analyticsService;
  private final RateLimitingService rateLimitingService;

  public AnalyticsController(
      AnalyticsService analyticsService, RateLimitingService rateLimitingService) {
    this.analyticsService = analyticsService;
    this.rateLimitingService = rateLimitingService;
  }

  @GetMapping(value = "/regions", produces = "application/json")
  @Operation(summary = "Get available regions")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Regions listed",
        content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class))))
  })
  public ArrayResponse<String> getRegions(@AuthenticationPrincipal Jwt jwt) {
    if (!rateLimitingService.tryConsumeAnalytics(jwt, "regions")) {
      throw new RateLimitException();
    }
    return ArrayResponse.of(analyticsService.getAvailableRegions(), response -> response);
  }

  @GetMapping(value = "/profit/{region}", produces = "application/json")
  @Operation(summary = "Get regional profitability")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Profitability computed",
        content = @Content(schema = @Schema(implementation = RegionalProfitabilityResponse.class))),
    @ApiResponse(
        responseCode = "429",
        description = "Rate limit exceeded",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  public ObjectResponse<RegionalProfitabilityResponse> getRegionalProfitability(
      @PathVariable String region,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate,
      @AuthenticationPrincipal Jwt jwt) {
    if (!rateLimitingService.tryConsumeAnalytics(jwt, "profit-" + region)) {
      throw new RateLimitException();
    }
    return ObjectResponse.of(
        analyticsService.calculateRegionalProfitability(region, startDate, endDate),
        response -> response);
  }

  @GetMapping(value = "/top-customers", produces = "application/json")
  @Operation(summary = "Get top customers by loyalty tier")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Top customers listed",
        content =
            @Content(
                array =
                    @ArraySchema(schema = @Schema(implementation = CustomerTierResponse.class)))),
    @ApiResponse(
        responseCode = "429",
        description = "Rate limit exceeded",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  public ArrayResponse<CustomerTierResponse> getTopCustomers(
      @RequestParam(required = false) String region,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate,
      @AuthenticationPrincipal Jwt jwt) {
    if (!rateLimitingService.tryConsumeAnalytics(jwt, "top-customers")) {
      throw new RateLimitException();
    }
    List<CustomerTierResponse> responses =
        analyticsService.getTopCustomers(region, startDate, endDate);
    return ArrayResponse.of(responses, response -> response);
  }

  @GetMapping(value = "/category-performance", produces = "application/json")
  @Operation(summary = "Get category discount performance")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Category metrics listed",
        content =
            @Content(
                array =
                    @ArraySchema(
                        schema = @Schema(implementation = CategoryPerformanceResponse.class)))),
    @ApiResponse(
        responseCode = "429",
        description = "Rate limit exceeded",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  public ArrayResponse<CategoryPerformanceResponse> getCategoryPerformance(
      @RequestParam(required = false) String region,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate,
      @AuthenticationPrincipal Jwt jwt) {
    if (!rateLimitingService.tryConsumeAnalytics(jwt, "category-performance")) {
      throw new RateLimitException();
    }
    List<CategoryPerformanceResponse> responses =
        analyticsService.getCategoryPerformance(region, startDate, endDate);
    return ArrayResponse.of(responses, response -> response);
  }

  @GetMapping(value = "/delivery-report", produces = "application/json")
  @Operation(summary = "Get delivery latency report")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Delivery report listed",
        content =
            @Content(
                array =
                    @ArraySchema(schema = @Schema(implementation = DeliveryReportResponse.class)))),
    @ApiResponse(
        responseCode = "429",
        description = "Rate limit exceeded",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  public ArrayResponse<DeliveryReportResponse> getDeliveryReport(
      @RequestParam(required = false) String region,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate,
      @AuthenticationPrincipal Jwt jwt) {
    if (!rateLimitingService.tryConsumeAnalytics(jwt, "delivery-report")) {
      throw new RateLimitException();
    }
    List<DeliveryReportResponse> responses =
        analyticsService.getDeliveryReport(region, startDate, endDate);
    return ArrayResponse.of(responses, response -> response);
  }

  @GetMapping(value = "/risk-assessment", produces = "application/json")
  @Operation(summary = "Get return risk assessment")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Risk assessment listed",
        content =
            @Content(
                array =
                    @ArraySchema(schema = @Schema(implementation = RiskAssessmentResponse.class)))),
    @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
  })
  public ArrayResponse<RiskAssessmentResponse> getRiskAssessment(
      @RequestParam(required = false) String region,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate,
      @AuthenticationPrincipal Jwt jwt) {
    if (!rateLimitingService.tryConsumeAnalytics(jwt, "risk-assessment")) {
      throw new RateLimitException();
    }
    List<RiskAssessmentResponse> responses =
        analyticsService.getRiskAssessment(region, startDate, endDate);
    return ArrayResponse.of(responses, response -> response);
  }

  @GetMapping(value = "/clv/{customerId}", produces = "application/json")
  @Operation(summary = "Get customer lifetime value")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "CLV calculated",
        content = @Content(schema = @Schema(implementation = CustomerClvResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Customer data not found",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "429",
        description = "Rate limit exceeded",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  public ObjectResponse<CustomerClvResponse> getCustomerClv(
      @PathVariable String customerId, @AuthenticationPrincipal Jwt jwt) {
    if (!rateLimitingService.tryConsumeAnalytics(jwt, "clv-" + customerId)) {
      throw new RateLimitException();
    }
    return ObjectResponse.of(analyticsService.getCustomerClv(customerId), response -> response);
  }

  @GetMapping(value = "/seasonal-trends", produces = "application/json")
  @Operation(summary = "Get seasonal trend analysis")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Seasonal trends listed",
        content =
            @Content(
                array =
                    @ArraySchema(schema = @Schema(implementation = SeasonalTrendResponse.class)))),
    @ApiResponse(
        responseCode = "429",
        description = "Rate limit exceeded",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  public ArrayResponse<SeasonalTrendResponse> getSeasonalTrends(
      @RequestParam(required = false) String region,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate,
      @AuthenticationPrincipal Jwt jwt) {
    if (!rateLimitingService.tryConsumeAnalytics(jwt, "seasonal-trends")) {
      throw new RateLimitException();
    }
    List<SeasonalTrendResponse> responses =
        analyticsService.getSeasonalTrends(region, startDate, endDate);
    return ArrayResponse.of(responses, response -> response);
  }
}
