package br.edu.ifsp.foodflow.app.web.controllers;

import br.edu.ifsp.foodflow.app.web.BaseRoutesControllerTest;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class AuthControllerTest extends BaseRoutesControllerTest {
    @Nested
    @DisplayName("Register tests (/auth/register)")
    class RegisterTests {
        @Test
        @DisplayName("Should register user returning 200 with valid payload")
        void shouldRegisterUserReturning200WithValidPayload() {
            var payload = Map.of(
                    "name", "Ana Souza",
                    "username", "ana.souza",
                    "email", "ana.souza@example.com",
                    "password", "admin123",
                    "role", "WAITER"
            );

            given()
                    .contentType(ContentType.JSON)
                    .body(payload)
                    .when()
                    .post("/auth/register")
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(200);
        }
    }
}
