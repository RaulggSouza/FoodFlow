package br.edu.ifsp.foodflow.app.web.controllers;

import br.edu.ifsp.foodflow.app.domain.table.Table;
import br.edu.ifsp.foodflow.app.domain.table.TableRepository;
import br.edu.ifsp.foodflow.app.web.utils.EntityBuilder;
import br.edu.ifsp.foodflow.app.web.SecuredRoutesControllerTest;
import io.restassured.filter.log.LogDetail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.hamcrest.Matchers.equalTo;

public class TableControllerTest extends SecuredRoutesControllerTest {
    @Autowired
    private TableRepository tableRepository;

    @Test
    @DisplayName("Should list tables returning 200")
    void shouldListTablesReturning200() {
        Table table = tableRepository.save(EntityBuilder.createRandomTable());

        givenAuthenticated()
                .when()
                .get("/tables")
                .then()
                .log()
                .ifValidationFails(LogDetail.BODY)
                .statusCode(200)
                .body("find { it.tableNumber == " + table.getTableNumber() + " }.status", equalTo("AVAILABLE"));
    }
}
