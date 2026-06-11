package br.edu.ifsp.foodflow.app.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("UiTest")
public class OrdersPageObjectTest extends BaseSeleniumTest {

    @Test
    @DisplayName("Deve listar comandas ativas")
    void shouldListActiveOrders() {
        OrdersPageObject ordersPage = registerAndLoginNewWaiter().navigateToOrders();

        assertThat(ordersPage.hasOrderForTable(1));
    }

    @Test
    @DisplayName("Deve navegar de comandas para dashboard")
    void shouldNavigateFromOrdersToDashboard() {
        OrdersPageObject ordersPage = registerAndLoginNewWaiter().navigateToOrders();

        DashboardPageObject dashboardPage = ordersPage.navigateToDashboard();

        assertThat(dashboardPage.currentUrl()).contains("/dashboard");
    }

    @Test
    @DisplayName("Deve exibir detalhes de uma comanda com itens")
    void shouldShowDetailsForOrderWithItems() {
        OrdersPageObject ordersPage = registerAndLoginNewWaiter().navigateToOrders();

        ordersPage.openDetails(1);

        assertThat(ordersPage.detailsTotal()).contains("R$");
    }

    @Test
    @DisplayName("Deve adicionar item sem observação e sem complemento")
    void shouldAddItemWithoutObservationAndAddOn() {
        OrdersPageObject ordersPage = registerAndLoginNewWaiter().navigateToOrders();

        ordersPage.addItemToOrder(1, "Batata Frita");

        assertThat(ordersPage.hasOrderForTable(1));
    }

    @Test
    @DisplayName("Deve adicionar item somente com observação")
    void shouldAddItemWithObservationOnly() {
        OrdersPageObject ordersPage = registerAndLoginNewWaiter().navigateToOrders();

        ordersPage.addItemToOrder(1, "Refrigerante", "sem gelo");

        assertThat(ordersPage.hasOrderForTable(1));
    }

    @Test
    @DisplayName("Deve adicionar item somente com complemento")
    void shouldAddItemWithAddOnOnly() {
        OrdersPageObject ordersPage = registerAndLoginNewWaiter().navigateToOrders();

        ordersPage.addItemToOrder(1, "X-Burguer", "", "Cheddar");

        assertThat(ordersPage.hasOrderForTable(1));
    }

    @Test
    @DisplayName("Deve avançar item pendente para preparo")
    void shouldAdvancePendingItemToPreparation() {
        DashboardPageObject dashboardPage = registerAndLoginNewWaiter();
        int tableNumber = dashboardPage.firstAvailableTableNumber();
        OrdersPageObject ordersPage = dashboardPage.openOrderForAvailableTable(tableNumber);

        ordersPage.addItemToOrder(tableNumber, "X-Burguer");
        ordersPage.advanceFirstPendingItem(tableNumber);

        assertThat(ordersPage.hasPendingAction(tableNumber)).isFalse();
        ordersPage.closeOrderSuccessfully(tableNumber, 1).finishCloseSuccessModal();
    }

    @Test
    @DisplayName("Deve avançar item em preparo para pronto")
    void shouldAdvancePreparingItemToFinished() {
        DashboardPageObject dashboardPage = registerAndLoginNewWaiter();
        int tableNumber = dashboardPage.firstAvailableTableNumber();
        OrdersPageObject ordersPage = dashboardPage.openOrderForAvailableTable(tableNumber);

        ordersPage.addItemToOrder(tableNumber, "X-Burguer");
        ordersPage.advanceFirstPendingItem(tableNumber);
        ordersPage.markFirstPreparingItemAsReady(tableNumber);

        assertThat(ordersPage.hasPendingAction(tableNumber)).isFalse();
        ordersPage.closeOrderSuccessfully(tableNumber, 1).finishCloseSuccessModal();
    }

    @Test
    @DisplayName("Deve impedir remoção de item em preparo ou pronto")
    void shouldBlockRemovalOfLockedItem() {
        DashboardPageObject dashboardPage = registerAndLoginNewWaiter();
        int tableNumber = dashboardPage.firstAvailableTableNumber();
        OrdersPageObject ordersPage = dashboardPage.openOrderForAvailableTable(tableNumber);

        ordersPage.addItemToOrder(tableNumber, "X-Burguer");
        ordersPage.advanceFirstPendingItem(tableNumber);

        assertThat(ordersPage.hasBlockedRemoveButton(tableNumber));
        ordersPage.closeOrderSuccessfully(tableNumber, 1).finishCloseSuccessModal();
    }

    @Test
    @DisplayName("Deve remover item pendente")
    void shouldRemovePendingItem() {
        DashboardPageObject dashboardPage = registerAndLoginNewWaiter();
        int tableNumber = dashboardPage.firstAvailableTableNumber();
        OrdersPageObject ordersPage = dashboardPage.openOrderForAvailableTable(tableNumber);

        ordersPage.addItemToOrder(tableNumber, "Suco Natural");
        ordersPage.addItemToOrder(tableNumber, "Batata Frita");
        ordersPage.requestRemoveFirstRemovableItem(tableNumber);
        ordersPage.confirmRemoveItem();

        assertThat(ordersPage.hasBlockedRemoveButton(tableNumber));
        ordersPage.closeOrderSuccessfully(tableNumber, 1).finishCloseSuccessModal();
    }

    @Test
    @DisplayName("Deve bloquear fechamento de comanda com zero pessoas")
    void shouldBlockClosingOrderWithZeroPeople() {
        OrdersPageObject ordersPage = registerAndLoginNewWaiter().navigateToOrders();

        ordersPage.openCloseOrderModal(1);
        ordersPage.fillPeopleCount(0);

        assertThat(ordersPage.isCloseBlockedByPeopleCountValidation());
    }

    @Test
    @DisplayName("Deve fechar comanda com item e uma pessoa")
    void shouldCloseOrderWithItemAndOnePerson() {
        DashboardPageObject dashboardPage = registerAndLoginNewWaiter();
        int tableNumber = dashboardPage.firstAvailableTableNumber();
        OrdersPageObject ordersPage = dashboardPage.openOrderForAvailableTable(tableNumber);

        ordersPage.addItemToOrder(tableNumber, "X-Burguer");
        ordersPage.closeOrderSuccessfully(tableNumber, 1).finishCloseSuccessModal();

        assertThat(ordersPage.hasOrderForTable(tableNumber)).isFalse();
    }

}
