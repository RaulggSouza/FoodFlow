package br.edu.ifsp.foodflow.app.web.controllers;

import br.edu.ifsp.foodflow.app.domain.table.Table;
import br.edu.ifsp.foodflow.app.domain.table.TableRepository;
import br.edu.ifsp.foodflow.app.utils.EntityBuilder;
import br.edu.ifsp.foodflow.app.web.SecuredRoutesControllerTest;
import io.restassured.filter.log.LogDetail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class OrderControllerTest extends SecuredRoutesControllerTest {
    @Autowired
    private TableRepository tableRepository;

    @Test
    @DisplayName("Should open new table command returning 201 with valid table number as payload")
    void shouldOpenNewTableCommandReturning201WithValidTableNumberAsPayload() {
        final Table table = EntityBuilder.createRandomTable();
        tableRepository.save(table);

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
