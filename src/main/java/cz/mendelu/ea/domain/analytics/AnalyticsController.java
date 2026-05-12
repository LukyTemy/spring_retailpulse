package cz.mendelu.ea.domain.analytics;

import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/analytics")
@Validated
@Tag(name = "Analytics", description = "Business analytics endpoints")
public class AnalyticsController {

  private final AnalyticsService analyticsService;

  public AnalyticsController(AnalyticsService analyticsService) {
    this.analyticsService = analyticsService;
  }

  @GetMapping(value = "/regions", produces = "application/json")
  @Operation(summary = "Get available regions")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "Regions listed")})
  public ArrayResponse<String> getRegions() {
    return ArrayResponse.of(analyticsService.getAvailableRegions(), response -> response);
  }

  @GetMapping(value = "/profit/{region}", produces = "application/json")
  @Operation(summary = "Get regional profitability")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "Profitability computed")})
  public ObjectResponse<RegionalProfitabilityResponse> getRegionalProfitability(
      @PathVariable String region,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate) {
    return ObjectResponse.of(
        analyticsService.calculateRegionalProfitability(region, startDate, endDate),
        response -> response);
  }

  @GetMapping(value = "/top-customers", produces = "application/json")
  @Operation(summary = "Get top customers by loyalty tier")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "Top customers listed")})
  public ArrayResponse<CustomerTierResponse> getTopCustomers(
      @RequestParam(required = false) String region,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate) {
    List<CustomerTierResponse> responses =
        analyticsService.getTopCustomers(region, startDate, endDate);
    return ArrayResponse.of(responses, response -> response);
  }

  @GetMapping(value = "/category-performance", produces = "application/json")
  @Operation(summary = "Get category discount performance")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "Category metrics listed")})
  public ArrayResponse<CategoryPerformanceResponse> getCategoryPerformance(
      @RequestParam(required = false) String region,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate) {
    List<CategoryPerformanceResponse> responses =
        analyticsService.getCategoryPerformance(region, startDate, endDate);
    return ArrayResponse.of(responses, response -> response);
  }

  @GetMapping(value = "/delivery-report", produces = "application/json")
  @Operation(summary = "Get delivery latency report")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "Delivery report listed")})
  public ArrayResponse<DeliveryReportResponse> getDeliveryReport(
      @RequestParam(required = false) String region,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate) {
    List<DeliveryReportResponse> responses =
        analyticsService.getDeliveryReport(region, startDate, endDate);
    return ArrayResponse.of(responses, response -> response);
  }

  @GetMapping(value = "/risk-assessment", produces = "application/json")
  @Operation(summary = "Get return risk assessment")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "Risk assessment listed")})
  public ArrayResponse<RiskAssessmentResponse> getRiskAssessment(
      @RequestParam(required = false) String region,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate) {
    List<RiskAssessmentResponse> responses =
        analyticsService.getRiskAssessment(region, startDate, endDate);
    return ArrayResponse.of(responses, response -> response);
  }

  @GetMapping(value = "/clv/{customerId}", produces = "application/json")
  @Operation(summary = "Get customer lifetime value")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "CLV calculated"),
    @ApiResponse(responseCode = "404", description = "Customer data not found")
  })
  public ObjectResponse<CustomerClvResponse> getCustomerClv(@PathVariable String customerId) {
    return ObjectResponse.of(analyticsService.getCustomerClv(customerId), response -> response);
  }

  @GetMapping(value = "/seasonal-trends", produces = "application/json")
  @Operation(summary = "Get seasonal trend analysis")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "Seasonal trends listed")})
  public ArrayResponse<SeasonalTrendResponse> getSeasonalTrends(
      @RequestParam(required = false) String region,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate) {
    List<SeasonalTrendResponse> responses =
        analyticsService.getSeasonalTrends(region, startDate, endDate);
    return ArrayResponse.of(responses, response -> response);
  }
}
