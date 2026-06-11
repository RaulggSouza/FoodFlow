package br.edu.ifsp.foodflow.app.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("UI")
public class LoginPageObjectTest extends BaseSeleniumTest {

    @Test
    @DisplayName("Deve autenticar usuário com credenciais válidas")
    void shouldAuthenticateUserWithValidCredentials() {
        DashboardPageObject dashboardPage = registerAndLoginNewWaiter();

        assertTrue(dashboardPage.currentUrl().contains("/dashboard"));
    }
}
