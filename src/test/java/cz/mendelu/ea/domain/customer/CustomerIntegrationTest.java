package cz.mendelu.ea.domain.customer;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.is;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql("/test-data/cleanup.sql")
@Sql("/test-data/base-customers.sql")
public class CustomerIntegrationTest {

    private static final String BASE_URI = "http://localhost";

    @LocalServerPort private int port;

    @BeforeEach
    public void configureRestAssured() {
        RestAssured.baseURI = BASE_URI;
        RestAssured.port = port;
    }

    @Test
    public void testGetAllCustomers() {
        given()
                .when()
                .get("/customers")
                .then()
                .statusCode(200)
                .body("items.size()", is(2))
                .body("items.customerId", containsInAnyOrder("C1", "C2"))
                .body("items.region", containsInAnyOrder("Central", "East"));
    }

    @Test
    public void testCreateCustomer() {
        var newCustomer = new CustomerRequest(25, "Male", "West");

        String id = given()
                .contentType(ContentType.JSON)
                .body(newCustomer)
                .when()
                .post("/customers")
                .then()
                .statusCode(201)
                .extract()
                .path("content.customerId");

        when()
                .get("/customers/" + id)
                .then()
                .statusCode(200)
                .body("content.customerId", is(id))
                .body("content.region", is("West"));
    }

    @Test
    public void testGetCustomerById() {
        given()
                .when()
                .get("/customers/C1")
                .then()
                .statusCode(200)
                .body("content.customerId", is("C1"))
                .body("content.age", is(30));
    }
}