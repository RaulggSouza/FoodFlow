package br.edu.ifsp.foodflow.app.web.controllers;

import br.edu.ifsp.foodflow.app.domain.table.Table;
import br.edu.ifsp.foodflow.app.domain.table.TableRepository;
import br.edu.ifsp.foodflow.app.utils.EntityBuilder;
import br.edu.ifsp.foodflow.app.web.SecuredRoutesControllerTest;
import io.restassured.filter.log.LogDetail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class OrderControllerTest extends SecuredRoutesControllerTest {
    @Autowired
    private TableRepository tableRepository;
    private Table table;

    @BeforeEach
    void setUp() {
        table = EntityBuilder.createRandomTable();
        tableRepository.save(table);
    }

    @Test
    @DisplayName("Should return 400 for opening new table command with null userId in payload")
    void shouldReturn400ForOpeningNewTableCommandWithNullUserIdInPayload() {
        String route = String.format("/orders/%d/open", table.getTableNumber());

        givenAuthenticated()
                .body("{\"userId\": null}")
                .when()
                .post(route)
                .then()
                .log()
                .ifValidationFails(LogDetail.BODY).statusCode(400);
    }

    @Test
    @DisplayName("Should open new table command returning 201 with valid table number as payload")
    void shouldOpenNewTableCommandReturning201WithValidTableNumberAsPayload() {
        var bodyMap = Map.of("userId", authenticatedUser.getId().toString());
        String route = String.format("/orders/%d/open", table.getTableNumber());

        givenAuthenticated()
                .body(bodyMap)
                .when()
                .post(route)
                .then()
                .log()
                .ifValidationFails(LogDetail.BODY).statusCode(201)
                .body("orderId", notNullValue())
                .body("tableNumber", equalTo(table.getTableNumber()))
                .body("createdAt", notNullValue());
    }
}
