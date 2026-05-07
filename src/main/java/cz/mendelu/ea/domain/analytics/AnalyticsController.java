package cz.mendelu.ea.domain.analytics;

import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/analytics")
public class AnalyticsController {

  private final AnalyticsService analyticsService;

  public AnalyticsController(AnalyticsService analyticsService) {
    this.analyticsService = analyticsService;
  }

  @GetMapping(value = "/profit/{region}", produces = "application/json")
  public ObjectResponse<RegionalProfitabilityResponse> getRegionalProfitability(
      @PathVariable String region) {
    return ObjectResponse.of(analyticsService.calculateRegionalProfitability(region), response -> response);
  }

  @GetMapping(value = "/top-customers", produces = "application/json")
  public ArrayResponse<CustomerTierResponse> getTopCustomers() {
    List<CustomerTierResponse> responses = analyticsService.getTopCustomers();
    return ArrayResponse.of(responses, response -> response);
  }

  @GetMapping(value = "/category-performance", produces = "application/json")
  public ArrayResponse<CategoryPerformanceResponse> getCategoryPerformance() {
    List<CategoryPerformanceResponse> responses = analyticsService.getCategoryPerformance();
    return ArrayResponse.of(responses, response -> response);
  }

  @GetMapping(value = "/delivery-report", produces = "application/json")
  public ArrayResponse<DeliveryReportResponse> getDeliveryReport() {
    List<DeliveryReportResponse> responses = analyticsService.getDeliveryReport();
    return ArrayResponse.of(responses, response -> response);
  }

  @GetMapping(value = "/risk-assessment", produces = "application/json")
  public ArrayResponse<RiskAssessmentResponse> getRiskAssessment() {
    List<RiskAssessmentResponse> responses = analyticsService.getRiskAssessment();
    return ArrayResponse.of(responses, response -> response);
  }

  @GetMapping(value = "/clv/{customerId}", produces = "application/json")
  public ObjectResponse<CustomerClvResponse> getCustomerClv(@PathVariable String customerId) {
    return ObjectResponse.of(analyticsService.getCustomerClv(customerId), response -> response);
  }

  @GetMapping(value = "/seasonal-trends", produces = "application/json")
  public ArrayResponse<SeasonalTrendResponse> getSeasonalTrends() {
    List<SeasonalTrendResponse> responses = analyticsService.getSeasonalTrends();
    return ArrayResponse.of(responses, response -> response);
  }
}
