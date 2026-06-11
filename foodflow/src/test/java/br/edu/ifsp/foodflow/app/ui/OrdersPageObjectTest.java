package br.edu.ifsp.foodflow.app.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("UI")
public class OrdersPageObjectTest extends BaseSeleniumTest {

    @Test
    @DisplayName("Deve listar comandas ativas")
    void shouldListActiveOrders() {
        OrdersPageObject ordersPage = registerAndLoginNewWaiter().navigateToOrders();

        assertThat(ordersPage.hasOrderForTable(1));
    }
}
