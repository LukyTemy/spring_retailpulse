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
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@Profile("!test")
public class DataImporter {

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

    try (CSVReader reader = new CSVReader(new InputStreamReader(resource.getInputStream()))) {
      reader.skip(1);

      Map<String, Customer> customerCache = new HashMap<>();
      Map<String, Product> productCache = new HashMap<>();
      Map<String, ShippingDetail> shippingDetailCache = new HashMap<>();

      String[] nextLine;
      int count = 0;
      int skipped = 0;

      while ((nextLine = reader.readNext()) != null) {
        String orderId = nextLine[0];
        String customerId = nextLine[1];
        String productId = nextLine[2];
        String category = nextLine[3];
        double price = Double.parseDouble(nextLine[4]);
        double discount = Double.parseDouble(nextLine[5]);
        int quantity = Integer.parseInt(nextLine[6]);
        String paymentMethod = nextLine[7];
        LocalDate orderDate = LocalDate.parse(nextLine[8]);
        int deliveryDays = Integer.parseInt(nextLine[9]);
        String region = nextLine[10];
        String returned = nextLine[11];
        double totalAmount = Double.parseDouble(nextLine[12]);
        double shippingCost = Double.parseDouble(nextLine[13]);
        double profitMargin = Double.parseDouble(nextLine[14]);
        int customerAge = Integer.parseInt(nextLine[15]);
        String customerGender = nextLine[16];

        // Keep importer idempotent for already loaded datasets.
        if (orderRepository.existsById(orderId)) {
          skipped++;
          continue;
        }

        Customer customer =
            customerCache.computeIfAbsent(
                customerId,
                id ->
                    customerRepository.save(new Customer(id, customerAge, customerGender, region)));

        Product product =
            productCache.computeIfAbsent(
                productId,
                id -> {
                  Product p = new Product();
                  p.setProductId(id);
                  p.setCategory(category);
                  return productRepository.save(p);
                });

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

        Order savedOrder = orderRepository.save(order);

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(savedOrder);
        orderItem.setProduct(product);
        orderItem.setQuantity(quantity);
        orderItem.setDiscountApplied(discount);
        orderItem.setTotalAmount(totalAmount);
        orderItemRepository.save(orderItem);

        shippingDetailCache.computeIfAbsent(
            orderId,
            id -> {
              ShippingDetail shippingDetail = new ShippingDetail();
              shippingDetail.setOrder(savedOrder);
              shippingDetail.setShippingCost(shippingCost);
              shippingDetail.setDeliveryTimeDays(deliveryDays);
              shippingDetail.setReturned(returned);
              return shippingDetailRepository.save(shippingDetail);
            });

        count++;
      }
      log.info("Loaded {} orders successfully (skipped existing: {}).", count, skipped);

    } catch (Exception e) {
      log.error("Error parsing CSV file", e);
    }
  }
}
