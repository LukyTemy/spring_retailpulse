package cz.mendelu.ea.domain.user;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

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
public class UserIntegrationTest {

  @Autowired private AuthHelper auth;
  @LocalServerPort private int port;

  private static final String BASE_URI = "http://localhost";

  @BeforeEach
  public void setup() {
    RestAssured.baseURI = BASE_URI;
    RestAssured.port = port;
  }

  @Test
  void testGetUsers_Unauthorized() {
    given().when().get("/users").then().statusCode(401);
  }

  @Test
  void testGetUsers_ForbiddenForOfficer() {
    var token = auth.login("officer-test");
    given().auth().oauth2(token).when().get("/users").then().statusCode(403);
  }

  @Test
  void testCreateGetUpdateDeleteUser_AsSuperAdmin() {
    var token = auth.login("admin-test");

    int id =
        given()
            .auth()
            .oauth2(token)
            .contentType(ContentType.JSON)
            .body(
                """
            {
              "keycloakId": "kc-1",
              "username": "api-user",
              "email": "api-user@example.com",
              "passwordHash": "hash123",
              "role": "OFFICER"
            }
            """)
            .when()
            .post("/users")
            .then()
            .statusCode(201)
            .body("content.id", notNullValue())
            .body("content.username", is("api-user"))
            .extract()
            .path("content.id");

    given()
        .auth()
        .oauth2(token)
        .when()
        .get("/users/" + id)
        .then()
        .statusCode(200)
        .body("content.id", is(id))
        .body("content.email", is("api-user@example.com"));

    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
            {
              "keycloakId": "kc-1-updated",
              "username": "api-user-updated",
              "email": "api-user-updated@example.com",
              "passwordHash": "hash999",
              "role": "SUPERADMIN"
            }
            """)
        .when()
        .put("/users/" + id)
        .then()
        .statusCode(202)
        .body("content.id", is(id))
        .body("content.username", is("api-user-updated"))
        .body("content.role", is("SUPERADMIN"));

    given().auth().oauth2(token).when().delete("/users/" + id).then().statusCode(204);

    given().auth().oauth2(token).when().get("/users/" + id).then().statusCode(404);
  }

  @Test
  void testCreateUser_ForbiddenForOfficer() {
    var token = auth.login("officer-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
            {
              "keycloakId": "kc-2",
              "username": "officer-user",
              "email": "officer-user@example.com",
              "passwordHash": "hash123",
              "role": "OFFICER"
            }
            """)
        .when()
        .post("/users")
        .then()
        .statusCode(403);
  }

  @Test
  void testGetUserById_NotFound() {
    var token = auth.login("admin-test");
    given().auth().oauth2(token).when().get("/users/9999").then().statusCode(404);
  }

  @Test
  void testCreateUser_MissingUsername_BadRequest() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
            {
              "email": "no-name@example.com",
              "passwordHash": "hash",
              "role": "OFFICER"
            }
            """)
        .when()
        .post("/users")
        .then()
        .statusCode(400);
  }

  @Test
  void testCreateUser_MissingEmail_BadRequest() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
            {
              "username": "no-email",
              "passwordHash": "hash",
              "role": "OFFICER"
            }
            """)
        .when()
        .post("/users")
        .then()
        .statusCode(400);
  }

  @Test
  void testUpdateUser_NotFound() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
            {
              "username": "ghost",
              "email": "ghost@example.com",
              "passwordHash": "hash",
              "role": "OFFICER"
            }
            """)
        .when()
        .put("/users/9999")
        .then()
        .statusCode(404);
  }

  @Test
  void testUpdateUser_MissingRole_BadRequest() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(
            """
            {
              "username": "admin-test",
              "email": "admin-test@example.com",
              "passwordHash": "hash"
            }
            """)
        .when()
        .put("/users/1")
        .then()
        .statusCode(400);
  }

  @Test
  void testDeleteUser_NotFound() {
    var token = auth.login("admin-test");
    given().auth().oauth2(token).when().delete("/users/9999").then().statusCode(404);
  }

  @Test
  void testGetAllUsers_Authenticated() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .when()
        .get("/users")
        .then()
        .statusCode(200)
        .body("items.size()", is(2))
        .body("items.username", containsInAnyOrder("admin-test", "officer-test"));
  }

  @Test
  void testSearchUsers_ByUsername() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .queryParam("search", "admin")
        .when()
        .get("/users")
        .then()
        .statusCode(200)
        .body("items.size()", is(1))
        .body("items[0].username", is("admin-test"));
  }

  @Test
  void testSortUsers_ByRoleDescending() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .queryParam("sort", "role")
        .queryParam("direction", "desc")
        .when()
        .get("/users")
        .then()
        .statusCode(200)
        .body("items.username", contains("admin-test", "officer-test"));
  }

  @Test
  void testGetUsersSecondPage_Empty() {
    var token = auth.login("admin-test");
    given()
        .auth()
        .oauth2(token)
        .queryParam("page", 2)
        .when()
        .get("/users")
        .then()
        .statusCode(200)
        .body("items.size()", is(0))
        .body("page", is(2));
  }
}
