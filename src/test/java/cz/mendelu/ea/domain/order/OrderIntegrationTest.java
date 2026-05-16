package cz.mendelu.ea.domain.order;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.is;

import cz.mendelu.ea.utils.AuthHelper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql("/test-data/cleanup.sql")
@Sql("/test-data/base-data.sql")
class OrderIntegrationTest {

  @Autowired private AuthHelper auth;

  private static final String BASE_URI = "http://localhost";

  @LocalServerPort private int port;

  @BeforeEach
  void configureRestAssured() {
    RestAssured.baseURI = BASE_URI;
    RestAssured.port = port;
  }

  @Test
  void testGetOrders_Unauthorized() {
    given().when().get("/orders").then().statusCode(401);
  }

  @Test
  void testCreateOrder_Unauthorized() {
    given()
        .contentType(ContentType.JSON)
        .body(
            "{\"customerId\": \"C1\", \"productId\": \"P1\", \"price\": 100.0, \"discount\": 0.0, \"quantity\": 1, \"paymentMethod\": \"Card\", \"orderDate\": \"2026-01-01\", \"deliveryTimeDays\": 3, \"returned\": \"No\", \"totalAmount\": 100.0, \"shippingCost\": 10.0, \"profitMargin\": 20.0}")
        .when()
        .post("/orders/O-UNAUTH")
        .then()
        .statusCode(401);
  }

  @Test
  void testCreateOrder_ForbiddenForOfficer() {
    var token = auth.login("officer-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            "{\"customerId\": \"C1\", \"productId\": \"P1\", \"price\": 100.0, \"discount\": 0.0, \"quantity\": 1, \"paymentMethod\": \"Card\", \"orderDate\": \"2026-01-01\", \"deliveryTimeDays\": 3, \"returned\": \"No\", \"totalAmount\": 100.0, \"shippingCost\": 10.0, \"profitMargin\": 20.0}")
        .when()
        .post("/orders/O-FORBIDDEN")
        .then()
        .statusCode(403);
  }

  @Test
  void testGetOrders_AllowedForOfficer() {
    var token = auth.login("officer-test");
    given().auth().oauth2(token).when().get("/orders").then().statusCode(200);
  }

  @Test
  void testGetAllOrders() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .when()
        .get("/orders")
        .then()
        .statusCode(200)
        .body("items.size()", is(2))
        .body("items.orderId", containsInAnyOrder("O1", "O2"));
  }

  @Test
  void testGetOrderById() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .when()
        .get("/orders/O1")
        .then()
        .statusCode(200)
        .body("content.orderId", is("O1"))
        .body("content.customerId", is("C1"))
        .body("content.productId", is("P1"));
  }

  @Test
  void testCreateOrder() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType("application/json")
        .body(
            """
                    {
                      "customerId": "C1",
                      "productId": "P2",
                      "price": 90.0,
                      "discount": 5.0,
                      "quantity": 1,
                      "paymentMethod": "Card",
                      "orderDate": "2026-01-03",
                      "deliveryTimeDays": 4,
                      "returned": "No",
                      "totalAmount": 85.0,
                      "shippingCost": 9.0,
                      "profitMargin": 15.0
                    }
                    """)
        .when()
        .post("/orders/O3")
        .then()
        .statusCode(201)
        .body("content.orderId", is("O3"))
        .body("content.customerId", is("C1"))
        .body("content.productId", is("P2"));
  }

  @Test
  void testUpdateOrder() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType("application/json")
        .body(
            """
                    {
                      "customerId": "C2",
                      "productId": "P1",
                      "price": 110.0,
                      "discount": 0.0,
                      "quantity": 2,
                      "paymentMethod": "Cash",
                      "orderDate": "2026-01-02",
                      "deliveryTimeDays": 6,
                      "returned": "Yes",
                      "totalAmount": 220.0,
                      "shippingCost": 11.0,
                      "profitMargin": 35.0
                    }
                    """)
        .when()
        .put("/orders/O1")
        .then()
        .statusCode(202)
        .body("content.orderId", is("O1"))
        .body("content.customerId", is("C2"))
        .body("content.productId", is("P1"))
        .body("content.paymentMethod", is("Cash"));
  }

  @Test
  void testDeleteOrder() {
    var token = auth.login("admin-test");
    given().auth().oauth2(token).when().delete("/orders/O2").then().statusCode(204);

    given().auth().oauth2(token).when().get("/orders/O2").then().statusCode(404);
  }

  @Test
  void testDeleteOrder_NotFound() {
    var token = auth.login("admin-test");
    given().auth().oauth2(token).when().delete("/orders/UNKNOWN").then().statusCode(404);
  }

  @Test
  void testGetOrderById_NotFound() {
    var token = auth.login("admin-test");
    given().auth().oauth2(token).when().get("/orders/UNKNOWN").then().statusCode(404);
  }

  @Test
  void testUpdateOrder_NotFound() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
                    {
                      "customerId": "C1",
                      "productId": "P1",
                      "price": 100.0,
                      "discount": 0.0,
                      "quantity": 1,
                      "paymentMethod": "Card",
                      "orderDate": "2026-01-01",
                      "deliveryTimeDays": 3,
                      "returned": "No",
                      "totalAmount": 100.0,
                      "shippingCost": 10.0,
                      "profitMargin": 20.0
                    }
                    """)
        .when()
        .put("/orders/UNKNOWN")
        .then()
        .statusCode(404);
  }

  @Test
  void testCreateOrder_MissingCustomerId_BadRequest() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
                    {
                      "productId": "P1",
                      "price": 100.0,
                      "discount": 0.0,
                      "quantity": 1,
                      "paymentMethod": "Card",
                      "orderDate": "2026-01-01",
                      "deliveryTimeDays": 3,
                      "returned": "No",
                      "totalAmount": 100.0,
                      "shippingCost": 10.0,
                      "profitMargin": 20.0
                    }
                    """)
        .when()
        .post("/orders/O-BAD")
        .then()
        .statusCode(400);
  }

  @Test
  void testCreateOrder_CustomerNotFound() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
                    {
                      "customerId": "UNKNOWN",
                      "productId": "P1",
                      "price": 100.0,
                      "discount": 0.0,
                      "quantity": 1,
                      "paymentMethod": "Card",
                      "orderDate": "2026-01-01",
                      "deliveryTimeDays": 3,
                      "returned": "No",
                      "totalAmount": 100.0,
                      "shippingCost": 10.0,
                      "profitMargin": 20.0
                    }
                    """)
        .when()
        .post("/orders/O-MISSING-CUSTOMER")
        .then()
        .statusCode(404);
  }

  @Test
  void testCreateOrder_ProductNotFound() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
                    {
                      "customerId": "C1",
                      "productId": "UNKNOWN",
                      "price": 100.0,
                      "discount": 0.0,
                      "quantity": 1,
                      "paymentMethod": "Card",
                      "orderDate": "2026-01-01",
                      "deliveryTimeDays": 3,
                      "returned": "No",
                      "totalAmount": 100.0,
                      "shippingCost": 10.0,
                      "profitMargin": 20.0
                    }
                    """)
        .when()
        .post("/orders/O-MISSING-PRODUCT")
        .then()
        .statusCode(404);
  }

  @Test
  void testSearchOrders_ByPaymentMethod() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .queryParam("search", "Card")
        .when()
        .get("/orders")
        .then()
        .statusCode(200)
        .body("items.size()", is(1))
        .body("items[0].orderId", is("O1"))
        .body("items[0].paymentMethod", is("Card"));
  }

  @Test
  void testSortOrders_ByTotalAmountDescending() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .queryParam("sort", "totalAmount")
        .queryParam("direction", "desc")
        .when()
        .get("/orders")
        .then()
        .statusCode(200)
        .body("items.totalAmount", contains(180.0f, 50.0f));
  }

  @Test
  void testGetOrdersSecondPage_Empty() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .queryParam("page", 2)
        .when()
        .get("/orders")
        .then()
        .statusCode(200)
        .body("items.size()", is(0))
        .body("page", is(2));
  }

  @Test
  void testMarkOrderAsReturned() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .when()
        .put("/orders/O1/return")
        .then()
        .statusCode(202)
        .body("content.returned", is("Yes"));
  }

  @Test
  void testMarkOrderAsReturned_NotFound() {
    var token = auth.login("admin-test");
    given().auth().oauth2(token).when().put("/orders/UNKNOWN/return").then().statusCode(404);
  }

  @Test
  void testCancelOrder() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .when()
        .put("/orders/O1/cancel")
        .then()
        .statusCode(202)
        .body("content.returned", is("Cancelled"));
  }

  @Test
  void testCancelOrder_NotFound() {
    var token = auth.login("admin-test");
    given().auth().oauth2(token).when().put("/orders/UNKNOWN/cancel").then().statusCode(404);
  }
}
