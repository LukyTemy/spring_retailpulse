package cz.mendelu.ea.domain.shippingdetail;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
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
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql("/test-data/cleanup.sql")
@Sql("/test-data/base-data.sql")
public class ShippingDetailIntegrationTest {

  @Autowired private AuthHelper auth;
  @Autowired private CacheManager cacheManager;

  private static final String BASE_URI = "http://localhost";

  @LocalServerPort private int port;

  @BeforeEach
  public void configureRestAssured() {
    RestAssured.baseURI = BASE_URI;
    RestAssured.port = port;
    cacheManager.getCacheNames().forEach(name -> cacheManager.getCache(name).clear());
  }

  @Test
  public void testGetShippingDetails_Unauthorized() {
    given().when().get("/shipping-details").then().statusCode(401);
  }

  @Test
  public void testCreateShippingDetail_Unauthorized() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"orderId\": \"O1\", \"shippingCost\": 10.0, \"deliveryTimeDays\": 3, \"returned\": \"No\"}")
        .when()
        .post("/shipping-details")
        .then()
        .statusCode(401);
  }

  @Test
  public void testCreateShippingDetail_ForbiddenForOfficer() {
    var token = auth.login("officer-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            Map.of(
                "orderId", "O2",
                "shippingCost", 10.0,
                "deliveryTimeDays", 3,
                "returned", "No"))
        .when()
        .post("/shipping-details")
        .then()
        .statusCode(403);
  }

  @Test
  public void testGetShippingDetails_AllowedForOfficer() {
    var token = auth.login("officer-test");
    given().auth().oauth2(token).when().get("/shipping-details").then().statusCode(200);
  }

  @Test
  public void testGetAllShippingDetails() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .when()
        .get("/shipping-details")
        .then()
        .statusCode(200)
        .body("items.size()", is(1))
        .body("items[0].orderId", is("O1"))
        .body("items[0].returned", is("No"));
  }

  @Test
  public void testGetShippingDetailById() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .when()
        .get("/shipping-details/1")
        .then()
        .statusCode(200)
        .body("content.shippingDetailId", is(1))
        .body("content.orderId", is("O1"))
        .body("content.deliveryTimeDays", is(3));
  }

  @Test
  public void testGetShippingDetailByOrderId() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .when()
        .get("/shipping-details/order/O1")
        .then()
        .statusCode(200)
        .body("content.orderId", is("O1"))
        .body("content.shippingCost", is(12.0f));
  }

  @Test
  public void testCreateShippingDetail() {
    var token = auth.login("admin-test");
    int id =
        given()
            .auth()
            .oauth2(token)
            .contentType(ContentType.JSON)
            .body(
                Map.of(
                    "orderId", "O2", "shippingCost", 9.5, "deliveryTimeDays", 4, "returned", "Yes"))
            .when()
            .post("/shipping-details")
            .then()
            .statusCode(201)
            .extract()
            .path("content.shippingDetailId");

    given()
        .auth()
        .oauth2(token)
        .when()
        .get("/shipping-details/" + id)
        .then()
        .statusCode(200)
        .body("content.orderId", is("O2"))
        .body("content.deliveryTimeDays", is(4))
        .body("content.returned", is("Yes"));
  }

  @Test
  public void testCreateShippingDetail_MissingReturned_BadRequest() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
                    {
                      "orderId": "O2",
                      "shippingCost": 9.5,
                      "deliveryTimeDays": 4
                    }
                    """)
        .when()
        .post("/shipping-details")
        .then()
        .statusCode(400);
  }

  @Test
  public void testCreateShippingDetail_NullOrderId_BadRequest() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
                    {
                      "orderId": null,
                      "shippingCost": 9.5,
                      "deliveryTimeDays": 4,
                      "returned": "No"
                    }
                    """)
        .when()
        .post("/shipping-details")
        .then()
        .statusCode(400);
  }

  @Test
  public void testCreateShippingDetail_OrderNotFound() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            Map.of(
                "orderId", "UNKNOWN",
                "shippingCost", 9.5,
                "deliveryTimeDays", 4,
                "returned", "No"))
        .when()
        .post("/shipping-details")
        .then()
        .statusCode(404);
  }

  @Test
  public void testUpdateShippingDetail_NullShippingCost_BadRequest() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
                    {
                      "orderId": "O1",
                      "shippingCost": null,
                      "deliveryTimeDays": 3,
                      "returned": "No"
                    }
                    """)
        .when()
        .put("/shipping-details/1")
        .then()
        .statusCode(400);
  }

  @Test
  public void testGetShippingDetailById_NotFound() {
    var token = auth.login("admin-test");
    given().auth().oauth2(token).when().get("/shipping-details/9999").then().statusCode(404);
  }

  @Test
  public void testGetShippingDetailByOrderId_NotFound() {
    var token = auth.login("admin-test");
    given().auth().oauth2(token).when().get("/shipping-details/order/UNKNOWN").then().statusCode(404);
  }

  @Test
  public void testUpdateShippingDetail_NotFound() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            Map.of(
                "orderId", "O1",
                "shippingCost", 15.0,
                "deliveryTimeDays", 5,
                "returned", "Yes"))
        .when()
        .put("/shipping-details/9999")
        .then()
        .statusCode(404);
  }

  @Test
  public void testDeleteShippingDetail_NotFound() {
    var token = auth.login("admin-test");
    given().auth().oauth2(token).when().delete("/shipping-details/9999").then().statusCode(404);
  }

  @Test
  public void testUpdateAndDeleteShippingDetail() {
    var token = auth.login("admin-test");

    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            Map.of(
                "orderId", "O1",
                "shippingCost", 15.0,
                "deliveryTimeDays", 5,
                "returned", "Yes"))
        .when()
        .put("/shipping-details/1")
        .then()
        .statusCode(202)
        .body("content.shippingCost", is(15.0f))
        .body("content.deliveryTimeDays", is(5))
        .body("content.returned", is("Yes"));

    given().auth().oauth2(token).when().delete("/shipping-details/1").then().statusCode(204);

    given().auth().oauth2(token).when().get("/shipping-details/1").then().statusCode(404);
  }

  @Test
  public void testSearchShippingDetails_ByReturned() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .queryParam("search", "No")
        .when()
        .get("/shipping-details")
        .then()
        .statusCode(200)
        .body("items.size()", is(1))
        .body("items[0].returned", is("No"));
  }

  @Test
  public void testSortShippingDetails_ByShippingCostDescending() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            Map.of(
                "orderId", "O2",
                "shippingCost", 9.5,
                "deliveryTimeDays", 4,
                "returned", "Yes"))
        .when()
        .post("/shipping-details")
        .then()
        .statusCode(201);

    given()
        .auth()
        .oauth2(token)
        .queryParam("sort", "shippingCost")
        .queryParam("direction", "desc")
        .when()
        .get("/shipping-details")
        .then()
        .statusCode(200)
        .body("items.shippingCost", contains(12.0f, 9.5f));
  }

  @Test
  public void testGetShippingDetailsSecondPage_Empty() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .queryParam("page", 2)
        .when()
        .get("/shipping-details")
        .then()
        .statusCode(200)
        .body("items.size()", is(0))
        .body("page", is(2));
  }
}
