package cz.mendelu.ea.domain.product;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import cz.mendelu.ea.utils.AuthHelper;
import cz.mendelu.ea.utils.response.ObjectResponse;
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
        .auth()
        .oauth2(token)
        .when()
        .get("/products")
        .then()
        .statusCode(200)
        .body("items.size()", is(2))
        .body("page", is(1))
        .body("items.productId", containsInAnyOrder("P1", "P2"));
  }

  @Test
  void testGetProductsSearchByCategory() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .queryParam("search", "electro")
        .when()
        .get("/products")
        .then()
        .statusCode(200)
        .body("items.size()", is(1))
        .body("items[0].productId", is("P1"))
        .body("items[0].category", is("Electronics"))
        .body("page", is(1));
  }

  @Test
  void testGetProductsSortByCategoryDescending() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .queryParam("sort", "category")
        .queryParam("direction", "desc")
        .when()
        .get("/products")
        .then()
        .statusCode(200)
        .body("items.category", contains("Home", "Electronics"));
  }

  @Test
  void testGetProductsSecondPage() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .queryParam("page", 2)
        .when()
        .get("/products")
        .then()
        .statusCode(200)
        .body("items.size()", is(0))
        .body("page", is(2));
  }

  @Test
  void testGetProductById() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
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
        .auth()
        .oauth2(token)
        .contentType("application/json")
        .body("""
            {
              "category": "Books"
            }
            """)
        .when()
        .post("/products")
        .then()
        .statusCode(201)
        .body("content.productId", notNullValue())
        .body("content.category", is("Books"));
  }

  @Test
  void testUpdateProduct() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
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
  void testGetProducts_Unauthorized() {
    given().when().get("/products").then().statusCode(401);
  }

  @Test
  void testCreateProduct_Unauthorized() {
    given()
        .contentType("application/json")
        .body("{\"category\": \"Books\"}")
        .when()
        .post("/products")
        .then()
        .statusCode(401);
  }

  @Test
  void testCreateProduct_ForbiddenForOfficer() {
    var token = auth.login("officer-test");
    given()
        .auth()
        .oauth2(token)
        .contentType("application/json")
        .body("{\"category\": \"Books\"}")
        .when()
        .post("/products")
        .then()
        .statusCode(403);
  }

  @Test
  void testGetProducts_AllowedForOfficer() {
    var token = auth.login("officer-test");
    given().auth().oauth2(token).when().get("/products").then().statusCode(200);
  }

  @Test
  void testGetProductById_NotFound() {
    var token = auth.login("admin-test");
    given().auth().oauth2(token).when().get("/products/UNKNOWN").then().statusCode(404);
  }

  @Test
  void testUpdateProduct_NotFound() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType("application/json")
        .body("{\"category\": \"Gaming\"}")
        .when()
        .put("/products/UNKNOWN")
        .then()
        .statusCode(404);
  }

  @Test
  void testUpdateProduct_MissingCategory_BadRequest() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType("application/json")
        .body("{}")
        .when()
        .put("/products/P1")
        .then()
        .statusCode(400);
  }

  @Test
  void testCreateProduct_MissingCategory_BadRequest() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType("application/json")
        .body("{}")
        .when()
        .post("/products")
        .then()
        .statusCode(400);
  }

  @Test
  void testDeleteProduct() {
    var token = auth.login("admin-test");

    var response =
        given()
            .auth()
            .oauth2(token)
            .contentType("application/json")
            .body("{\"category\": \"To Be Deleted\"}")
            .when()
            .post("/products")
            .then()
            .statusCode(201)
            .extract()
            .as(ObjectResponse.class);

    java.util.Map content = (java.util.Map) response.getContent();
    String generatedId = (String) content.get("productId");

    given().auth().oauth2(token).when().delete("/products/" + generatedId).then().statusCode(204);

    given().auth().oauth2(token).when().get("/products/" + generatedId).then().statusCode(404);
  }

  @Test
  void testDeleteProduct_NotFound() {
    var token = auth.login("admin-test");
    given().auth().oauth2(token).when().delete("/products/UNKNOWN").then().statusCode(404);
  }
}
