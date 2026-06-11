package br.edu.ifsp.foodflow.app.web.controllers;

import br.edu.ifsp.foodflow.app.domain.addOn.AddOn;
import br.edu.ifsp.foodflow.app.domain.addOn.AddOnRepository;
import br.edu.ifsp.foodflow.app.domain.menuItem.MenuItem;
import br.edu.ifsp.foodflow.app.domain.menuItem.MenuItemRepository;
import br.edu.ifsp.foodflow.app.web.utils.EntityBuilder;
import br.edu.ifsp.foodflow.app.web.SecuredRoutesControllerTest;
import io.restassured.filter.log.LogDetail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.hamcrest.Matchers.equalTo;

public class MenuControllerTest extends SecuredRoutesControllerTest {
    @Autowired
    private MenuItemRepository menuItemRepository;
    @Autowired
    private AddOnRepository addOnRepository;

    @Test
    @DisplayName("Should list menu items returning 200")
    void shouldListMenuItemsReturning200() {
        MenuItem menuItem = menuItemRepository.save(EntityBuilder.createRandomMenuItem(35.9));

        givenAuthenticated()
                .when()
                .get("/menu/items")
                .then()
                .log()
                .ifValidationFails(LogDetail.BODY)
                .statusCode(200)
                .body("find { it.id == '" + menuItem.getId() + "' }.name", equalTo(menuItem.getName()))
                .body("find { it.id == '" + menuItem.getId() + "' }.availableQuantity", equalTo(menuItem.getAvailableQuantity()));
    }

    @Test
    @DisplayName("Should list addons returning 200")
    void shouldListAddonsReturning200() {
        AddOn randomAddOn = EntityBuilder.createRandomAddOn(5.0);
        AddOn addOn = addOnRepository.save(randomAddOn);

        givenAuthenticated()
                .when()
                .get("/menu/addons")
                .then()
                .log()
                .ifValidationFails(LogDetail.BODY)
                .statusCode(200)
                .body("find { it.id == '" + addOn.getId() + "' }.name", equalTo(randomAddOn.getName()))
                .body("find { it.id == '" + addOn.getId() + "' }.price", equalTo(5.0f));
    }
}
