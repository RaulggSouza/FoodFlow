package br.edu.ifsp.foodflow.app.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("UiTest")
public class DashboardPageObjectTest extends BaseSeleniumTest {

    @Test
    @DisplayName("Deve listar mesas após autenticação")
    void shouldListTablesAfterAuthentication() {
        DashboardPageObject dashboardPage = registerAndLoginNewWaiter();

        assertThat(dashboardPage.hasTable(1));
    }

    @Test
    @DisplayName("Deve filtrar mesas ocupadas")
    void shouldFilterOccupiedTables() {
        DashboardPageObject dashboardPage = registerAndLoginNewWaiter();

        dashboardPage.filterOccupiedTables();

        assertThat(dashboardPage.hasAnyTableVisible());
        assertThat(dashboardPage.hasTable(10)).isFalse();
    }

    @Test
    @DisplayName("Deve filtrar mesas livres")
    void shouldFilterAvailableTables() {
        DashboardPageObject dashboardPage = registerAndLoginNewWaiter();
        int availableTableNumber = dashboardPage.firstAvailableTableNumber();

        dashboardPage.filterAvailableTables();

        assertThat(dashboardPage.hasTable(availableTableNumber));
        assertThat(dashboardPage.hasTable(1)).isFalse();
    }

    @Test
    @DisplayName("Deve permitir abrir modal para mesa disponível")
    void shouldOpenModalForAvailableTable() {
        DashboardPageObject dashboardPage = registerAndLoginNewWaiter();

        dashboardPage.openTableModal(10);
        dashboardPage.cancelOpenOrder();

        assertThat(dashboardPage.currentUrl()).contains("/dashboard");
    }

    @Test
    @DisplayName("Deve manter mesa ocupada indisponível para abertura")
    void shouldKeepOccupiedTableDisabledForOpening() {
        DashboardPageObject dashboardPage = registerAndLoginNewWaiter();

        assertThat(dashboardPage.isTableEnabled(1)).isFalse();
    }

    @Test
    @DisplayName("Deve sair do sistema a partir do dashboard")
    void shouldLogoutFromDashboard() {
        DashboardPageObject dashboardPage = registerAndLoginNewWaiter();

        LoginPageObject loginPage = dashboardPage.logout();

        assertThat(loginPage.currentUrl()).contains("/login");
    }

}
