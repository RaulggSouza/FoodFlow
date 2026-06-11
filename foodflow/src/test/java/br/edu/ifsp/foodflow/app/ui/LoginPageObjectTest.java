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

    @Test
    @DisplayName("Deve bloquear envio com usuário vazio")
    void shouldBlockSubmitWithEmptyUsername() {
        LoginPageObject loginPage = LoginPageObject.openAt(driver);

        loginPage.fillPassword("123456");
        loginPage.submit();

        assertTrue(loginPage.isSubmitBlockedByBrowserValidation());
    }

    @Test
    @DisplayName("Deve bloquear envio com senha vazia")
    void shouldBlockSubmitWithEmptyPassword() {
        LoginPageObject loginPage = LoginPageObject.openAt(driver);

        loginPage.fillUsername("usuario.valido");
        loginPage.submit();

        assertTrue(loginPage.isSubmitBlockedByBrowserValidation());
    }
}
