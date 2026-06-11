package br.edu.ifsp.foodflow.app.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("UI")
public class DashboardPageObjectTest extends BaseSeleniumTest {

    @Test
    @DisplayName("Deve listar mesas após autenticação")
    void shouldListTablesAfterAuthentication() {
        DashboardPageObject dashboardPage = registerAndLoginNewWaiter();

        assertThat(dashboardPage.hasTable(1));
    }
}
