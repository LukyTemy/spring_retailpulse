package cz.mendelu.ea.utils.data;

import com.opencsv.CSVReader;
import cz.mendelu.ea.domain.customer.Customer;
import cz.mendelu.ea.domain.customer.CustomerRepository;
import cz.mendelu.ea.domain.order.Order;
import cz.mendelu.ea.domain.order.OrderRepository;
import cz.mendelu.ea.domain.orderitem.OrderItem;
import cz.mendelu.ea.domain.orderitem.OrderItemRepository;
import cz.mendelu.ea.domain.product.Product;
import cz.mendelu.ea.domain.product.ProductRepository;
import cz.mendelu.ea.domain.shippingdetail.ShippingDetail;
import cz.mendelu.ea.domain.shippingdetail.ShippingDetailRepository;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

@Service
@Profile("!test")
public class DataImporter {

  private static final Logger log = LoggerFactory.getLogger(DataImporter.class);

  private final CustomerRepository customerRepository;
  private final ProductRepository productRepository;
  private final OrderRepository orderRepository;
  private final OrderItemRepository orderItemRepository;
  private final ShippingDetailRepository shippingDetailRepository;
  private final ResourceLoader resourceLoader;

  public DataImporter(
      CustomerRepository customerRepository,
      ProductRepository productRepository,
      OrderRepository orderRepository,
      OrderItemRepository orderItemRepository,
      ShippingDetailRepository shippingDetailRepository,
      ResourceLoader resourceLoader) {
    this.customerRepository = customerRepository;
    this.productRepository = productRepository;
    this.orderRepository = orderRepository;
    this.orderItemRepository = orderItemRepository;
    this.shippingDetailRepository = shippingDetailRepository;
    this.resourceLoader = resourceLoader;
  }

  @PostConstruct
  @Transactional
  public void importData() {
    log.info("Starting data import...");
    Resource resource = resourceLoader.getResource("classpath:data/sales.csv");
    doImport(resource);
  }

  private void doImport(Resource resource) {
    try (CSVReader reader = new CSVReader(new InputStreamReader(resource.getInputStream()))) {
      reader.skip(1);

      Map<String, Customer> customerCache = new HashMap<>();
      Map<String, Product> productCache = new HashMap<>();
      Map<String, ShippingDetail> shippingDetailCache = new HashMap<>();

      Counters counters = new Counters();
      String[] nextLine;
      while ((nextLine = reader.readNext()) != null) {
        processLine(nextLine, customerCache, productCache, shippingDetailCache, counters);
      }

      log.info(
          "Loaded {} orders successfully (skipped existing: {}).",
          counters.count,
          counters.skipped);
    } catch (Exception e) {
      log.error("Error parsing CSV file", e);
    }
  }

  private void processLine(
      String[] nextLine,
      Map<String, Customer> customerCache,
      Map<String, Product> productCache,
      Map<String, ShippingDetail> shippingDetailCache,
      Counters counters) {
    LineData d = parseLine(nextLine);
    if (orderRepository.existsById(d.orderId)) {
      counters.skipped++;
      return;
    }
    processParsedLine(d, customerCache, productCache, shippingDetailCache);
    counters.count++;
  }

  private void processParsedLine(
      LineData d,
      Map<String, Customer> customerCache,
      Map<String, Product> productCache,
      Map<String, ShippingDetail> shippingDetailCache) {
    Order savedOrder = createAndSaveOrder(d, customerCache, productCache);
    createOrderItem(savedOrder, savedOrder.getProduct(), d.quantity, d.discount, d.totalAmount);
    createShippingDetailIfAbsent(
        savedOrder, shippingDetailCache, d.shippingCost, d.deliveryDays, d.returned);
  }

  private Order createAndSaveOrder(
      LineData d, Map<String, Customer> customerCache, Map<String, Product> productCache) {
    Customer customer =
        getOrCreateCustomer(d.customerId, d.customerAge, d.customerGender, d.region, customerCache);
    Product product = getOrCreateProduct(d.productId, d.category, productCache);
    return saveOrder(
        d.orderId,
        customer,
        product,
        d.price,
        d.discount,
        d.quantity,
        d.paymentMethod,
        d.orderDate,
        d.deliveryDays,
        d.returned,
        d.totalAmount,
        d.shippingCost,
        d.profitMargin);
  }

  private static class LineData {
    String orderId,
        customerId,
        productId,
        category,
        paymentMethod,
        region,
        returned,
        customerGender;
    double price, discount, totalAmount, shippingCost, profitMargin;
    int quantity, deliveryDays, customerAge;
    LocalDate orderDate;
  }

  private LineData parseLine(String[] nextLine) {
    LineData d = new LineData();
    d.orderId = nextLine[0];
    d.customerId = nextLine[1];
    d.productId = nextLine[2];
    d.category = nextLine[3];
    d.price = Double.parseDouble(nextLine[4]);
    d.discount = Double.parseDouble(nextLine[5]);
    d.quantity = Integer.parseInt(nextLine[6]);
    d.paymentMethod = nextLine[7];
    d.orderDate = LocalDate.parse(nextLine[8]);
    d.deliveryDays = Integer.parseInt(nextLine[9]);
    d.region = nextLine[10];
    d.returned = nextLine[11];
    d.totalAmount = Double.parseDouble(nextLine[12]);
    d.shippingCost = Double.parseDouble(nextLine[13]);
    d.profitMargin = Double.parseDouble(nextLine[14]);
    d.customerAge = Integer.parseInt(nextLine[15]);
    d.customerGender = nextLine[16];
    return d;
  }

  private Customer getOrCreateCustomer(
      String customerId, int age, String gender, String region, Map<String, Customer> cache) {
    return cache.computeIfAbsent(
        customerId, id -> customerRepository.save(new Customer(id, age, gender, region)));
  }

  private Product getOrCreateProduct(
      String productId, String category, Map<String, Product> cache) {
    return cache.computeIfAbsent(
        productId,
        id -> {
          Product p = new Product();
          p.setProductId(id);
          p.setCategory(category);
          return productRepository.save(p);
        });
  }

  private Order saveOrder(
      String orderId,
      Customer customer,
      Product product,
      double price,
      double discount,
      int quantity,
      String paymentMethod,
      LocalDate orderDate,
      int deliveryDays,
      String returned,
      double totalAmount,
      double shippingCost,
      double profitMargin) {
    Order order = new Order();
    order.setOrderId(orderId);
    order.setCustomer(customer);
    order.setProduct(product);
    order.setPrice(price);
    order.setDiscount(discount);
    order.setQuantity(quantity);
    order.setPaymentMethod(paymentMethod);
    order.setOrderDate(orderDate);
    order.setDeliveryTimeDays(deliveryDays);
    order.setReturned(returned);
    order.setTotalAmount(totalAmount);
    order.setShippingCost(shippingCost);
    order.setProfitMargin(profitMargin);
    return orderRepository.save(order);
  }

  private void createOrderItem(
      Order savedOrder, Product product, int quantity, double discount, double totalAmount) {
    OrderItem orderItem = new OrderItem();
    orderItem.setOrder(savedOrder);
    orderItem.setProduct(product);
    orderItem.setQuantity(quantity);
    orderItem.setDiscountApplied(discount);
    orderItem.setTotalAmount(totalAmount);
    orderItemRepository.save(orderItem);
  }

  private void createShippingDetailIfAbsent(
      Order savedOrder,
      Map<String, ShippingDetail> cache,
      double shippingCost,
      int deliveryDays,
      String returned) {
    cache.computeIfAbsent(
        savedOrder.getOrderId(),
        id -> {
          ShippingDetail shippingDetail = new ShippingDetail();
          shippingDetail.setOrder(savedOrder);
          shippingDetail.setShippingCost(shippingCost);
          shippingDetail.setDeliveryTimeDays(deliveryDays);
          shippingDetail.setReturned(returned);
          return shippingDetailRepository.save(shippingDetail);
        });
  }

  private static class Counters {
    int count = 0;
    int skipped = 0;
  }
}
