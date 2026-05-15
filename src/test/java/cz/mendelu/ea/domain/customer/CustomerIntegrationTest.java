package cz.mendelu.ea.domain.customer;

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
  public void testGetCustomers_Unauthorized() {
    given().when().get("/customers").then().statusCode(401);
  }

  @Test
  public void testCreateCustomer_Unauthorized() {
    given()
        .contentType("application/json")
        .body("{\"age\": 28, \"gender\": \"Male\", \"region\": \"West\"}")
        .when()
        .post("/customers/C-UNAUTH")
        .then()
        .statusCode(401);
  }

  @Test
  public void testCreateCustomer_ForbiddenForOfficer() {
    var token = auth.login("officer-test");
    given()
        .auth()
        .oauth2(token)
        .contentType("application/json")
        .body("{\"age\": 28, \"gender\": \"Male\", \"region\": \"West\"}")
        .when()
        .post("/customers/C-FORBIDDEN")
        .then()
        .statusCode(403);
  }

  @Test
  public void testGetCustomers_AllowedForOfficer() {
    var token = auth.login("officer-test");
    given().auth().oauth2(token).when().get("/customers").then().statusCode(200);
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

  @Test
  public void testCreateAndUpdateAndDeleteCustomer() {
    var token = auth.login("admin-test");

    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body("{\"age\": 28, \"gender\": \"Male\", \"region\": \"West\"}")
        .when()
        .post("/customers/C-NEW")
        .then()
        .statusCode(201)
        .body("content.customerId", is("C-NEW"))
        .body("content.age", is(28));

    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body("{\"age\": 29, \"gender\": \"Male\", \"region\": \"North\"}")
        .when()
        .put("/customers/C-NEW")
        .then()
        .statusCode(202)
        .body("content.customerId", is("C-NEW"))
        .body("content.age", is(29))
        .body("content.region", is("North"));

    given().auth().oauth2(token).when().delete("/customers/C-NEW").then().statusCode(204);

    given().auth().oauth2(token).when().get("/customers/C-NEW").then().statusCode(404);
  }

  @Test
  public void testUpdateCustomer_NotFound() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body("{\"age\": 30, \"gender\": \"Female\", \"region\": \"Central\"}")
        .when()
        .put("/customers/UNKNOWN")
        .then()
        .statusCode(404);
  }

  @Test
  public void testDeleteCustomer_NotFound() {
    var token = auth.login("admin-test");
    given().auth().oauth2(token).when().delete("/customers/UNKNOWN").then().statusCode(404);
  }

  @Test
  public void testSearchCustomers_ByRegion() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .queryParam("search", "Central")
        .when()
        .get("/customers")
        .then()
        .statusCode(200)
        .body("items.size()", is(1))
        .body("items[0].customerId", is("C1"))
        .body("items[0].region", is("Central"));
  }

  @Test
  public void testSortCustomers_ByAgeDescending() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .queryParam("sort", "age")
        .queryParam("direction", "desc")
        .when()
        .get("/customers")
        .then()
        .statusCode(200)
        .body("items.age", contains(45, 30));
  }

  @Test
  public void testGetCustomersSecondPage_Empty() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .queryParam("page", 2)
        .when()
        .get("/customers")
        .then()
        .statusCode(200)
        .body("items.size()", is(0))
        .body("page", is(2));
  }
}
