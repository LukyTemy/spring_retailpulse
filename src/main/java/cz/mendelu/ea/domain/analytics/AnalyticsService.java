package cz.mendelu.ea.domain.analytics;

import cz.mendelu.ea.domain.customer.Customer;
import cz.mendelu.ea.domain.customer.CustomerRepository;
import cz.mendelu.ea.domain.order.Order;
import cz.mendelu.ea.domain.order.OrderRepository;
import cz.mendelu.ea.domain.orderitem.OrderItem;
import cz.mendelu.ea.domain.orderitem.OrderItemRepository;
import cz.mendelu.ea.domain.shippingdetail.ShippingDetailRepository;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import java.time.YearMonth;
import java.util.*;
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

  public List<CategoryPerformanceResponse> getCategoryPerformance() {
    List<OrderItem> items = toList(orderItemRepository.findAll());
    Map<String, List<Double>> performanceMap = new HashMap<>();

    for (OrderItem item : items) {
      if (item.getProduct() != null) {
        String cat = item.getProduct().getCategory();
        double loss =
            (item.getDiscountApplied() != null ? item.getDiscountApplied() : 0.0)
                * item.getQuantity();
        performanceMap.computeIfAbsent(cat, k -> new ArrayList<>()).add(loss);
      }
    }

    List<CategoryPerformanceResponse> responses = new ArrayList<>();
    performanceMap.forEach(
        (cat, losses) -> {
          double total = losses.stream().mapToDouble(Double::doubleValue).sum();
          responses.add(
              new CategoryPerformanceResponse(
                  cat, losses.size(), round(total / losses.size()), round(total)));
        });
    return responses;
  }

  public List<RiskAssessmentResponse> getRiskAssessment() {
    List<Order> orders = toList(orderRepository.findAll());
    Map<String, Integer> totalMap = new HashMap<>();
    Map<String, Integer> returnMap = new HashMap<>();

    for (Order o : orders) {
      if (o.getProduct() != null && o.getCustomer() != null) {
        String key = o.getCustomer().getAge() + "|" + o.getProduct().getCategory();
        totalMap.put(key, totalMap.getOrDefault(key, 0) + 1);
        if ("Yes".equalsIgnoreCase(o.getReturned())) {
          returnMap.put(key, returnMap.getOrDefault(key, 0) + 1);
        }
      }
    }

    List<RiskAssessmentResponse> responses = new ArrayList<>();
    totalMap.forEach(
        (key, total) -> {
          String[] parts = key.split("\\|");
          int returned = returnMap.getOrDefault(key, 0);
          double rate = (double) returned / total;
          responses.add(
              new RiskAssessmentResponse(
                  parts[0], parts[1], total, returned, round(rate), round(rate * 100)));
        });
    return responses;
  }

  public RegionalProfitabilityResponse calculateRegionalProfitability(String region) {
    List<Order> orders = toList(orderRepository.findAll());
    double revenue = 0;
    double shipping = 0;
    double loss = 0;
    int count = 0;

    for (Order o : orders) {
      if (o.getCustomer() != null && region.equalsIgnoreCase(o.getCustomer().getRegion())) {
        count++;
        revenue += o.getTotalAmount();
        shipping += o.getShippingCost();
        if ("Yes".equalsIgnoreCase(o.getReturned())) {
          loss += o.getTotalAmount();
        }
      }
    }
    return new RegionalProfitabilityResponse(
        region,
        count,
        round(revenue),
        round(shipping),
        round(loss),
        round(revenue - shipping - loss));
  }

  public List<CustomerTierResponse> getTopCustomers() {
    List<Customer> customers = toList(customerRepository.findAll());
    List<CustomerTierResponse> responses = new ArrayList<>();

    for (Customer c : customers) {
      double total = c.getOrders().stream().mapToDouble(Order::getTotalAmount).sum();
      if (total > 5000) {
        responses.add(
            new CustomerTierResponse(
                c.getCustomerId(), "Gold", c.getOrders().size(), round(total)));
      }
    }
    responses.sort(Comparator.comparingDouble(CustomerTierResponse::getTotalSpent).reversed());
    return responses;
  }

  public List<DeliveryReportResponse> getDeliveryReport() {
    List<Order> orders = toList(orderRepository.findAll());
    Map<String, List<Integer>> regionMap = new HashMap<>();

    for (Order o : orders) {
      if (o.getCustomer() != null) {
        regionMap
            .computeIfAbsent(o.getCustomer().getRegion(), k -> new ArrayList<>())
            .add(o.getDeliveryTimeDays());
      }
    }

    List<DeliveryReportResponse> responses = new ArrayList<>();
    regionMap.forEach(
        (reg, times) -> {
          double avg = times.stream().mapToInt(Integer::intValue).average().orElse(0);
          responses.add(new DeliveryReportResponse(reg, times.size(), 0, round(avg)));
        });
    return responses;
  }

  public CustomerClvResponse getCustomerClv(String customerId) {
    Customer c = customerRepository.findById(customerId).orElseThrow(() -> new NotFoundException());
    double total = c.getOrders().stream().mapToDouble(Order::getTotalAmount).sum();
    int count = c.getOrders().size();
    double avg = count > 0 ? total / count : 0;

    double freqWeight = clvFrequencyWeight(count);
    double recencyWeight = 1.0;

    double predicted = total * freqWeight * recencyWeight;
    return new CustomerClvResponse(
        customerId, count, round(total), round(avg), freqWeight, recencyWeight, round(predicted));
  }

  public List<SeasonalTrendResponse> getSeasonalTrends() {
    Map<YearMonth, Double> monthlyTotals = new TreeMap<>();

    for (OrderItem orderItem : toList(orderItemRepository.findAll())) {
      if (orderItem.getOrder() != null && orderItem.getOrder().getOrderDate() != null) {
        YearMonth month = YearMonth.from(orderItem.getOrder().getOrderDate());
        monthlyTotals.put(
            month, monthlyTotals.getOrDefault(month, 0.0) + orderItem.getTotalAmount());
      }
    }

    List<SeasonalTrendResponse> responses = new ArrayList<>();
    if (monthlyTotals.isEmpty()) {
      return responses;
    }

    final double alpha = 0.35;
    final double[] lastEma = {0.0};
    boolean isFirst = true;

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

  private double clvFrequencyWeight(int orderCount) {
    if (orderCount >= 20) return 1.30;
    if (orderCount >= 10) return 1.15;
    if (orderCount >= 5) return 1.05;
    return 0.95;
  }

  private double round(double value) {
    return Math.round(value * 100.0) / 100.0;
  }

  private <T> List<T> toList(Iterable<T> iterable) {
    List<T> list = new ArrayList<>();
    iterable.forEach(list::add);
    return list;
  }
}
