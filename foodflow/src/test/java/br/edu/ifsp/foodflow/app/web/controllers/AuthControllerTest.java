package br.edu.ifsp.foodflow.app.web.controllers;

import br.edu.ifsp.foodflow.app.web.BaseRoutesControllerTest;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;
import java.util.stream.Stream;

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

        @ParameterizedTest(name = "Invalid register payload: {0}")
        @MethodSource("invalidRegisterPayloads")
        @DisplayName("Should reject register returning 400 with invalid payload")
        void shouldRejectRegisterReturning400WithInvalidPayload(String scenario, Map<String, Object> payload) {
            given()
                    .contentType(ContentType.JSON)
                    .body(payload)
                    .when()
                    .post("/auth/register")
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(400);
        }

        static Stream<Arguments> invalidRegisterPayloads() {
            return Stream.of(
                    Arguments.of("blank name", Map.of(
                            "name", "",
                            "username", "ana",
                            "email", "ana@example.com",
                            "password", "admin123",
                            "role", "WAITER")
                    ),
                    Arguments.of("blank username", Map.of(
                            "name", "Ana",
                            "username", "",
                            "email", "ana@example.com",
                            "password", "admin123",
                            "role", "WAITER")
                    ),
                    Arguments.of("invalid email", Map.of(
                            "name", "Ana",
                            "username", "ana",
                            "email", "invalid-email",
                            "password", "admin123",
                            "role", "WAITER")
                    ),
                    Arguments.of("blank password", Map.of(
                            "name", "Ana",
                            "username", "ana",
                            "email", "ana@example.com",
                            "password", "",
                            "role", "WAITER")
                    )
            );
        }
    }
}
