package cz.mendelu.ea.domain.analytics;

import cz.mendelu.ea.domain.customer.Customer;
import cz.mendelu.ea.domain.customer.CustomerRepository;
import cz.mendelu.ea.domain.order.Order;
import cz.mendelu.ea.domain.order.OrderRepository;
import cz.mendelu.ea.domain.orderitem.OrderItem;
import cz.mendelu.ea.domain.orderitem.OrderItemRepository;
import cz.mendelu.ea.domain.shippingdetail.ShippingDetail;
import cz.mendelu.ea.domain.shippingdetail.ShippingDetailRepository;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import java.time.LocalDate;
import java.time.Period;
import java.time.YearMonth;
import java.util.*;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsService {

  private final OrderRepository orderRepository;
  private final OrderItemRepository orderItemRepository;
  private final ShippingDetailRepository shippingDetailRepository;
  private final CustomerRepository customerRepository;

  public AnalyticsService(
      OrderRepository orderRepository,
      OrderItemRepository orderItemRepository,
      ShippingDetailRepository shippingDetailRepository,
      CustomerRepository customerRepository) {
    this.orderRepository = orderRepository;
    this.orderItemRepository = orderItemRepository;
    this.shippingDetailRepository = shippingDetailRepository;
    this.customerRepository = customerRepository;
  }

  @Cacheable(value = "analytics", key = "'availableRegions'")
  public List<String> getAvailableRegions() {
    return toList(customerRepository.findAll()).stream()
        .map(Customer::getRegion)
        .filter(r -> r != null && !r.trim().isEmpty())
        .distinct()
        .sorted()
        .toList();
  }

  @Cacheable(value = "analytics", key = "{#root.methodName, #region, #startDate, #endDate}")
  public RegionalProfitabilityResponse calculateRegionalProfitability(
      String region, LocalDate startDate, LocalDate endDate) {
    List<Order> filtered =
        toList(orderRepository.findByCustomer_Region(region)).stream()
            .filter(o -> matchesFilters(o, null, startDate, endDate))
            .toList();

    int count = filtered.size();
    double revenue = filtered.stream().mapToDouble(Order::getTotalAmount).sum();
    double shipping = filtered.stream().mapToDouble(Order::getShippingCost).sum();
    double returnedLoss =
        filtered.stream()
            .filter(o -> isReturned(o.getReturned()))
            .mapToDouble(Order::getTotalAmount)
            .sum();
    double net = filtered.stream().mapToDouble(this::computeOrderNet).sum();

    return new RegionalProfitabilityResponse(
        region, count, round(revenue), round(shipping), round(returnedLoss), round(net));
  }

  @Cacheable(value = "analytics", key = "{#root.methodName, #region, #startDate, #endDate}")
  public List<CustomerTierResponse> getTopCustomers(
      String region, LocalDate startDate, LocalDate endDate) {
    List<CustomerTierResponse> responses = new ArrayList<>();
    for (Customer customer : toList(customerRepository.findAll())) {
      buildCustomerTier(customer, region, startDate, endDate).ifPresent(responses::add);
    }

    responses.sort(Comparator.comparingDouble(CustomerTierResponse::getTotalSpent).reversed());
    return responses;
  }

  @Cacheable(value = "analytics", key = "{#root.methodName, #region, #startDate, #endDate}")
  public List<CategoryPerformanceResponse> getCategoryPerformance(
      String region, LocalDate startDate, LocalDate endDate) {
    Map<String, double[]> stats = new HashMap<>();
    for (OrderItem item : toList(orderItemRepository.findAll())) {
      if (item.getProduct() != null
          && matchesFilters(item.getOrder(), region, startDate, endDate)) {
        updateCategoryStats(stats, item);
      }
    }

    List<CategoryPerformanceResponse> responses = new ArrayList<>();
    for (Map.Entry<String, double[]> entry : stats.entrySet()) {
      int itemCount = (int) entry.getValue()[0];
      double totalLoss = entry.getValue()[1];
      double avgLoss = itemCount == 0 ? 0.0 : totalLoss / itemCount;
      responses.add(
          new CategoryPerformanceResponse(
              entry.getKey(), itemCount, round(avgLoss), round(totalLoss)));
    }
    responses.sort(
        Comparator.comparingDouble(CategoryPerformanceResponse::getTotalRevenueLoss).reversed());
    return responses;
  }

  @Cacheable(value = "analytics", key = "{#root.methodName, #regionFilter, #startDate, #endDate}")
  public List<DeliveryReportResponse> getDeliveryReport(
      String regionFilter, LocalDate startDate, LocalDate endDate) {
    Map<String, List<WeightedDelivery>> groupedByRegion = new HashMap<>();
    for (ShippingDetail detail : toList(shippingDetailRepository.findAll())) {
      if (detail.getOrder() != null
          && detail.getOrder().getCustomer() != null
          && matchesFilters(detail.getOrder(), regionFilter, startDate, endDate)) {
        addWeightedDelivery(groupedByRegion, detail);
      }
    }

    List<DeliveryReportResponse> responses = new ArrayList<>();
    for (Map.Entry<String, List<WeightedDelivery>> entry : groupedByRegion.entrySet()) {
      responses.add(buildDeliveryReport(entry.getKey(), entry.getValue()));
    }

    responses.sort(Comparator.comparing(DeliveryReportResponse::getRegion));
    return responses;
  }

  @Cacheable(value = "analytics", key = "{#root.methodName, #region, #startDate, #endDate}")
  public List<RiskAssessmentResponse> getRiskAssessment(
      String region, LocalDate startDate, LocalDate endDate) {
    Map<String, RiskCounter> counters = collectRiskCounters(region, startDate, endDate);
    return buildRiskResponses(counters);
  }

  private Map<String, RiskCounter> collectRiskCounters(
      String region, LocalDate startDate, LocalDate endDate) {
    Map<String, RiskCounter> counters = new HashMap<>();
    for (Order order : toList(orderRepository.findAll())) {
      if (order.getProduct() != null
          && order.getCustomer() != null
          && matchesFilters(order, region, startDate, endDate)) {
        processRiskCounter(counters, order);
      }
    }
    return counters;
  }

  @Cacheable(value = "analytics", key = "{#root.methodName, #customerId}")
  public CustomerClvResponse getCustomerClv(String customerId) {
    List<OrderItem> orderItems =
        toList(orderItemRepository.findByOrder_Customer_CustomerId(customerId));
    if (orderItems.isEmpty()) throw new NotFoundException();

    ClvAccumulator acc = accumulateClv(orderItems);
    int orderCount = acc.uniqueOrders.size();
    double averageOrderValue = orderCount == 0 ? 0.0 : acc.totalSpent / orderCount;
    double frequencyWeight = clvFrequencyWeight(orderCount);
    double recencyWeight = clvRecencyWeight(acc.lastOrderDate);
    double clv = averageOrderValue * orderCount * frequencyWeight * recencyWeight;

    return new CustomerClvResponse(
        customerId,
        orderCount,
        round(acc.totalSpent),
        round(averageOrderValue),
        round(frequencyWeight),
        round(recencyWeight),
        round(clv));
  }

  @Cacheable(value = "analytics", key = "{#root.methodName, #region, #startDate, #endDate}")
  public List<SeasonalTrendResponse> getSeasonalTrends(
      String region, LocalDate startDate, LocalDate endDate) {
    Map<YearMonth, Double> monthlyTotals = new TreeMap<>();
    for (OrderItem orderItem : toList(orderItemRepository.findAll())) {
      if (orderItem.getOrder() != null
          && orderItem.getOrder().getOrderDate() != null
          && matchesFilters(orderItem.getOrder(), region, startDate, endDate)) {
        YearMonth month = YearMonth.from(orderItem.getOrder().getOrderDate());
        monthlyTotals.put(
            month, monthlyTotals.getOrDefault(month, 0.0) + orderItem.getTotalAmount());
      }
    }

    if (monthlyTotals.isEmpty()) return new ArrayList<>();
    return buildSeasonalResponses(monthlyTotals);
  }

  // helper methods extracted to keep public methods short
  private double computeOrderNet(Order order) {
    double orderNet = order.getTotalAmount() - order.getShippingCost();
    if (isReturned(order.getReturned())) {
      orderNet -= order.getTotalAmount();
    }
    if (order.getDiscount() > 20.0) {
      orderNet -= order.getTotalAmount() * 0.02;
    }
    return orderNet;
  }

  private java.util.Optional<CustomerTierResponse> buildCustomerTier(
      Customer customer, String region, LocalDate startDate, LocalDate endDate) {
    if (region != null && !region.isEmpty() && !region.equalsIgnoreCase(customer.getRegion()))
      return java.util.Optional.empty();
    List<Order> orders =
        toList(orderRepository.findByCustomer_CustomerId(customer.getCustomerId()));
    int orderCount = 0;
    double totalSpent = 0.0;
    for (Order order : orders) {
      if (matchesFilters(order, null, startDate, endDate)) {
        orderCount++;
        totalSpent += order.getTotalAmount();
      }
    }
    String tier = resolveTier(orderCount, totalSpent);
    if ("Gold".equals(tier))
      return java.util.Optional.of(
          new CustomerTierResponse(customer.getCustomerId(), tier, orderCount, round(totalSpent)));
    return java.util.Optional.empty();
  }

  private void updateCategoryStats(Map<String, double[]> stats, OrderItem item) {
    String category = item.getProduct().getCategory();
    stats.putIfAbsent(category, new double[] {0.0, 0.0});
    double expectedRevenue = item.getOrder().getPrice() * item.getQuantity();
    double actualRevenue = item.getTotalAmount();
    double loss = Math.max(expectedRevenue - actualRevenue, 0.0);
    stats.get(category)[0] += 1;
    stats.get(category)[1] += loss;
  }

  private List<RiskAssessmentResponse> buildRiskResponses(Map<String, RiskCounter> counters) {
    List<RiskAssessmentResponse> responses = new ArrayList<>();
    for (RiskCounter counter : counters.values()) {
      double returnRate = counter.total == 0 ? 0.0 : (double) counter.returned / counter.total;
      double riskScore =
          returnRate * ageWeight(counter.ageGroup) * categoryWeight(counter.category);
      responses.add(
          new RiskAssessmentResponse(
              counter.ageGroup,
              counter.category,
              counter.total,
              counter.returned,
              round(returnRate),
              round(riskScore)));
    }
    responses.sort(Comparator.comparingDouble(RiskAssessmentResponse::getRiskScore).reversed());
    return responses;
  }

  private static class ClvAccumulator {
    Set<String> uniqueOrders = new HashSet<>();
    double totalSpent = 0.0;
    LocalDate lastOrderDate = LocalDate.MIN;
  }

  private ClvAccumulator accumulateClv(List<OrderItem> orderItems) {
    ClvAccumulator acc = new ClvAccumulator();
    for (OrderItem orderItem : orderItems) {
      if (orderItem.getOrder() != null) {
        acc.uniqueOrders.add(orderItem.getOrder().getOrderId());
        acc.totalSpent += orderItem.getTotalAmount();
        LocalDate od = orderItem.getOrder().getOrderDate();
        if (od != null && od.isAfter(acc.lastOrderDate)) acc.lastOrderDate = od;
      }
    }
    return acc;
  }

  private void addWeightedDelivery(
      Map<String, List<WeightedDelivery>> groupedByRegion, ShippingDetail detail) {
    String region = detail.getOrder().getCustomer().getRegion();
    groupedByRegion.putIfAbsent(region, new ArrayList<>());
    double weight = Math.max(detail.getOrder().getTotalAmount(), 1.0);
    groupedByRegion.get(region).add(new WeightedDelivery(detail.getDeliveryTimeDays(), weight));
  }

  private DeliveryReportResponse buildDeliveryReport(
      String region, List<WeightedDelivery> deliveries) {
    deliveries.sort(Comparator.comparingInt(WeightedDelivery::days));
    int outliers = (int) Math.ceil(deliveries.size() * 0.05);
    int usableCount = Math.max(deliveries.size() - outliers, 1);
    double weightedSum = 0.0;
    double weightTotal = 0.0;
    for (int i = 0; i < usableCount; i++) {
      weightedSum += deliveries.get(i).days() * deliveries.get(i).weight();
      weightTotal += deliveries.get(i).weight();
    }
    double average = weightTotal == 0.0 ? 0.0 : weightedSum / weightTotal;
    return new DeliveryReportResponse(region, usableCount, outliers, round(average));
  }

  private void processRiskCounter(Map<String, RiskCounter> counters, Order order) {
    String ageGroup = toAgeGroup(order.getCustomer().getAge());
    String category = order.getProduct().getCategory();
    String key = ageGroup + "|" + category;
    counters.putIfAbsent(key, new RiskCounter(ageGroup, category));
    counters.get(key).record(isReturned(order.getReturned()));
  }

  private List<SeasonalTrendResponse> buildSeasonalResponses(Map<YearMonth, Double> monthlyTotals) {
    final double alpha = 0.35;
    final double[] lastEma = {0.0};
    boolean isFirst = true;
    List<SeasonalTrendResponse> responses = new ArrayList<>();
    for (Map.Entry<YearMonth, Double> entry : monthlyTotals.entrySet()) {
      double total = entry.getValue();
      String monthName = entry.getKey().getMonth().name();
      if (isFirst) {
        lastEma[0] = total;
        responses.add(new SeasonalTrendResponse(monthName, round(total), round(total), false));
        isFirst = false;
      } else {
        double currentEma = alpha * total + (1 - alpha) * lastEma[0];
        boolean anomaly = Math.abs(total - currentEma) > Math.max(currentEma * 0.25, 1.0);
        responses.add(
            new SeasonalTrendResponse(monthName, round(total), round(currentEma), anomaly));
        lastEma[0] = currentEma;
      }
    }
    return responses;
  }

  private boolean matchesFilters(
      Order order, String region, LocalDate startDate, LocalDate endDate) {
    if (order == null) return false;
    if (region != null && !region.isEmpty() && !region.equalsIgnoreCase("All")) {
      if (order.getCustomer() == null
          || !region.equalsIgnoreCase(order.getCustomer().getRegion())) {
        return false;
      }
    }
    if (startDate != null
        && order.getOrderDate() != null
        && order.getOrderDate().isBefore(startDate)) {
      return false;
    }
    if (endDate != null && order.getOrderDate() != null && order.getOrderDate().isAfter(endDate)) {
      return false;
    }
    return true;
  }

  private String resolveTier(int orderCount, double totalSpent) {
    if (orderCount >= 10 && totalSpent >= 1000) {
      return "Gold";
    }
    if (orderCount >= 5 || totalSpent >= 500) {
      return "Silver";
    }
    return "Bronze";
  }

  private boolean isReturned(String returnedValue) {
    if (returnedValue == null) {
      return false;
    }
    String normalized = returnedValue.trim().toLowerCase(Locale.ROOT);
    return normalized.equals("yes") || normalized.equals("true") || normalized.equals("1");
  }

  private String toAgeGroup(Integer age) {
    if (age == null) {
      return "UNKNOWN";
    }
    if (age < 30) {
      return "UNDER_30";
    }
    if (age <= 45) {
      return "30_TO_45";
    }
    return "OVER_45";
  }

  private double ageWeight(String ageGroup) {
    if ("UNDER_30".equals(ageGroup)) {
      return 1.05;
    }
    if ("OVER_45".equals(ageGroup)) {
      return 1.15;
    }
    return 1.0;
  }

  private double categoryWeight(String category) {
    if (category == null) {
      return 1.0;
    }
    String normalized = category.toLowerCase(Locale.ROOT);
    if (normalized.contains("fashion") || normalized.contains("lifestyle")) {
      return 1.1;
    }
    if (normalized.contains("electronics")) {
      return 1.05;
    }
    return 1.0;
  }

  private double clvFrequencyWeight(int orderCount) {
    if (orderCount >= 20) {
      return 1.30;
    }
    if (orderCount >= 10) {
      return 1.15;
    }
    if (orderCount >= 5) {
      return 1.05;
    }
    return 0.95;
  }

  private double clvRecencyWeight(LocalDate lastOrderDate) {
    if (lastOrderDate == null || lastOrderDate.equals(LocalDate.MIN)) {
      return 0.8;
    }
    Period period = Period.between(lastOrderDate, LocalDate.now());
    int months = Math.max(period.getYears() * 12 + period.getMonths(), 0);
    if (months <= 1) {
      return 1.2;
    }
    if (months <= 3) {
      return 1.1;
    }
    if (months <= 6) {
      return 1.0;
    }
    return 0.85;
  }

  private double round(double value) {
    return Math.round(value * 100.0) / 100.0;
  }

  private <T> List<T> toList(Iterable<T> iterable) {
    List<T> list = new ArrayList<>();
    iterable.forEach(list::add);
    return list;
  }

  private record WeightedDelivery(int days, double weight) {}

  private static class RiskCounter {
    private final String ageGroup;
    private final String category;
    private int total;
    private int returned;

    private RiskCounter(String ageGroup, String category) {
      this.ageGroup = ageGroup;
      this.category = category;
    }

    private void record(boolean isReturned) {
      total++;
      if (isReturned) {
        returned++;
      }
    }
  }
}
