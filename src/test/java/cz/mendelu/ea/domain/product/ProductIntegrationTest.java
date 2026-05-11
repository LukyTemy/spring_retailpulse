package cz.mendelu.ea.domain.product;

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
class ProductIntegrationTest {

  @Autowired private AuthHelper auth;

  private static final String BASE_URI = "http://localhost";

  @LocalServerPort private int port;

  @BeforeEach
  void configureRestAssured() {
    RestAssured.baseURI = BASE_URI;
    RestAssured.port = port;
  }

  @Test
  void testGetAllProducts() {
    var token = auth.login("admin-test");
    given()
            .auth().oauth2(token)
            .when()
            .get("/products")
            .then()
            .statusCode(200)
            .body("items.size()", is(2))
            .body("items.productId", containsInAnyOrder("P1", "P2"));
  }

  @Test
  void testGetProductById() {
    var token = auth.login("admin-test");
    given()
            .auth().oauth2(token)
            .when()
            .get("/products/P1")
            .then()
            .statusCode(200)
            .body("content.productId", is("P1"))
            .body("content.category", is("Electronics"));
  }

  @Test
  void testCreateProduct() {
    var token = auth.login("admin-test");
    given()
            .auth().oauth2(token)
            .contentType("application/json")
            .body("""
            {
              "category": "Books"
            }
            """)
            .when()
            .post("/products/P3")
            .then()
            .statusCode(201)
            .body("content.productId", is("P3"))
            .body("content.category", is("Books"));
  }

  @Test
  void testUpdateProduct() {
    var token = auth.login("admin-test");
    given()
            .auth().oauth2(token)
            .contentType("application/json")
            .body("""
            {
              "category": "Gaming"
            }
            """)
            .when()
            .put("/products/P1")
            .then()
            .statusCode(202)
            .body("content.productId", is("P1"))
            .body("content.category", is("Gaming"));
  }

  @Test
  void testDeleteProduct() {
    var token = auth.login("admin-test");

    given()
            .auth().oauth2(token)
            .contentType("application/json")
            .body("{\"category\": \"To Be Deleted\"}")
            .when()
            .post("/products/P_DELETE_ME")
            .then()
            .statusCode(201);

    given()
            .auth().oauth2(token)
            .when()
            .delete("/products/P_DELETE_ME")
            .then()
            .statusCode(204);

    given()
            .auth().oauth2(token)
            .when()
            .get("/products/P_DELETE_ME")
            .then()
            .statusCode(404);
  }
}