package com.ticketflow.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import com.ticketflow.TestClockConfig;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestClockConfig.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TicketApiTest {

    @LocalServerPort
    int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
    }

    @Test
    void listsSeededTickets() {
        given().when().get("/api/tickets")
                .then().statusCode(200).body("size()", is(4)).body("[0].title", is("Cannot log in"));
    }

    @Test
    void createsTicket() {
        given().contentType(ContentType.JSON)
                .body("{\"title\":\"New\",\"priority\":\"HIGH\"}")
                .when().post("/api/tickets")
                .then().statusCode(201).body("status", is("OPEN")).body("id", notNullValue());
    }

    @Test
    void rejectsTicketWithoutTitle() {
        given().contentType(ContentType.JSON)
                .body("{\"title\":\"\",\"priority\":\"HIGH\"}")
                .when().post("/api/tickets")
                .then().statusCode(400);
    }

    @Test
    void returns404ForUnknownTicket() {
        given().when().get("/api/tickets/999").then().statusCode(404);
    }

    @Test
    void resolvesOpenTicket() {
        given().when().post("/api/tickets/4/resolve")
                .then().statusCode(200).body("status", is("RESOLVED")).body("resolvedAt", notNullValue());
    }
}
