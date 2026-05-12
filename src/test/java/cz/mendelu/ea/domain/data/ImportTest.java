// package cz.mendelu.ea.domain.data;
//
// import static org.assertj.core.api.Assertions.assertThat;
//
// import cz.mendelu.ea.domain.order.OrderRepository;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.test.context.ActiveProfiles;
//
// @SpringBootTest
// @ActiveProfiles("default")
// class ImportTest {
//
//  @Autowired private OrderRepository orderRepository;
//
//  @Test
//  void testImportDataCount() {
//    long count = orderRepository.count();
//
//    System.out.println("Zkontrolováno řádků v DB: " + count);
//
//    assertThat(count)
//        .withFailMessage("Import selhal - v databázi není očekávaný počet 34500 řádků!")
//        .isEqualTo(34500L);
//  }
// }
