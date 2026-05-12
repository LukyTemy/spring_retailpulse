package cz.mendelu.ea.domain.orderitem;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

import cz.mendelu.ea.utils.AuthHelper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.util.Map;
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
public class OrderItemIntegrationTest {

  @Autowired private AuthHelper auth;

  private static final String BASE_URI = "http://localhost";

  @LocalServerPort private int port;

  @BeforeEach
  public void configureRestAssured() {
    RestAssured.baseURI = BASE_URI;
    RestAssured.port = port;
  }

  @Test
  public void testGetAllOrderItems() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .when()
        .get("/order-items")
        .then()
        .statusCode(200)
        .body("items.size()", is(1))
        .body("items[0].orderId", is("O1"))
        .body("items[0].productId", is("P1"));
  }

  @Test
  public void testGetOrderItemById() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .when()
        .get("/order-items/1")
        .then()
        .statusCode(200)
        .body("content.orderItemId", is(1))
        .body("content.orderId", is("O1"))
        .body("content.quantity", is(2));
  }

  @Test
  public void testCreateOrderItem() {
    var token = auth.login("admin-test");
    int id =
        given()
            .auth()
            .oauth2(token)
            .contentType(ContentType.JSON)
            .body(
                Map.of(
                    "orderId",
                    "O2",
                    "productId",
                    "P2",
                    "quantity",
                    3,
                    "discountApplied",
                    5.0,
                    "totalAmount",
                    145.0))
            .when()
            .post("/order-items")
            .then()
            .statusCode(201)
            .extract()
            .path("content.orderItemId");

    given()
        .auth()
        .oauth2(token)
        .when()
        .get("/order-items/" + id)
        .then()
        .statusCode(200)
        .body("content.orderId", is("O2"))
        .body("content.productId", is("P2"))
        .body("content.quantity", is(3));
  }

  @Test
  public void testCreateOrderItem_MissingQuantity_BadRequest() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
                    {
                      "orderId": "O2",
                      "productId": "P2",
                      "discountApplied": 5.0,
                      "totalAmount": 145.0
                    }
                    """)
        .when()
        .post("/order-items")
        .then()
        .statusCode(400);
  }

  @Test
  public void testCreateOrderItem_NullOrderId_BadRequest() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
                    {
                      "orderId": null,
                      "productId": "P2",
                      "quantity": 3,
                      "discountApplied": 5.0,
                      "totalAmount": 145.0
                    }
                    """)
        .when()
        .post("/order-items")
        .then()
        .statusCode(400);
  }

  @Test
  public void testUpdateOrderItem_MissingTotalAmount_BadRequest() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
                    {
                      "orderId": "O1",
                      "productId": "P1",
                      "quantity": 2,
                      "discountApplied": 10.0
                    }
                    """)
        .when()
        .put("/order-items/1")
        .then()
        .statusCode(400);
  }
}
