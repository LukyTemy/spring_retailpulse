package cz.mendelu.ea.domain.customer;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.is;

import cz.mendelu.ea.utils.AuthHelper;
import io.restassured.RestAssured;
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
public class CustomerIntegrationTest {

  @Autowired private AuthHelper auth;

  private static final String BASE_URI = "http://localhost";

  @LocalServerPort private int port;

  @BeforeEach
  public void configureRestAssured() {
    RestAssured.baseURI = BASE_URI;
    RestAssured.port = port;
  }

  @Test
  public void testGetAllCustomers() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .when()
        .get("/customers")
        .then()
        .statusCode(200)
        .body("items.size()", is(2))
        .body("items.customerId", containsInAnyOrder("C1", "C2"))
        .body("items.region", containsInAnyOrder("Central", "East"));
  }

  @Test
  public void testGetCustomerById() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .when()
        .get("/customers/C1")
        .then()
        .statusCode(200)
        .body("content.customerId", is("C1"))
        .body("content.age", is(30));
  }

  @Test
  public void testGetCustomerById_NotFound() {
    var token = auth.login("admin-test");
    given().auth().oauth2(token).when().get("/customers/UNKNOWN").then().statusCode(404);
  }

  @Test
  public void testCreateCustomer_MissingAge_BadRequest() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType("application/json")
        .body(
            """
                    {
                      "gender": "Female",
                      "region": "West"
                    }
                    """)
        .when()
        .post("/customers/C3")
        .then()
        .statusCode(400);
  }

  @Test
  public void testCreateCustomer_NullGender_BadRequest() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType("application/json")
        .body(
            """
                    {
                      "age": 29,
                      "gender": null,
                      "region": "West"
                    }
                    """)
        .when()
        .post("/customers/C3")
        .then()
        .statusCode(400);
  }

  @Test
  public void testUpdateCustomer_NullRegion_BadRequest() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType("application/json")
        .body(
            """
                    {
                      "age": 30,
                      "gender": "Female",
                      "region": null
                    }
                    """)
        .when()
        .put("/customers/C1")
        .then()
        .statusCode(400);
  }
}
