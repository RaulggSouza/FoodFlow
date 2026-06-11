package br.edu.ifsp.foodflow.app.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("UI")
public class LoginPageObjectTest extends BaseSeleniumTest {

    @Test
    @DisplayName("Deve autenticar usuário com credenciais válidas")
    void shouldAuthenticateUserWithValidCredentials() {
        DashboardPageObject dashboardPage = registerAndLoginNewWaiter();

        assertThat(dashboardPage.currentUrl()).contains("/dashboard");
    }

    @Test
    @DisplayName("Deve bloquear envio com usuário vazio")
    void shouldBlockSubmitWithEmptyUsername() {
        LoginPageObject loginPage = LoginPageObject.openAt(driver);

        loginPage.fillPassword("123456");
        loginPage.submit();

        assertThat(loginPage.isSubmitBlockedByBrowserValidation()).isTrue();
    }

    @Test
    @DisplayName("Deve bloquear envio com senha vazia")
    void shouldBlockSubmitWithEmptyPassword() {
        LoginPageObject loginPage = LoginPageObject.openAt(driver);

        loginPage.fillUsername("usuario.valido");
        loginPage.submit();

        assertThat(loginPage.isSubmitBlockedByBrowserValidation()).isTrue();
    }

    @Test
    @DisplayName("Deve exibir erro para usuário inválido e senha válida")
    void shouldShowErrorForInvalidUsernameAndValidPassword() {
        LoginPageObject loginPage = LoginPageObject.openAt(driver);

        loginPage.authenticateWithError("usuario-inexistente", "123456");

        assertThat(loginPage.pageErrorMessage().isEmpty()).isFalse();
        assertThat(loginPage.currentUrl()).contains("/login");
    }

    @Test
    @DisplayName("Deve exibir erro para usuário válido e senha inválida")
    void shouldShowErrorForValidUsernameAndInvalidPassword() {
        String username = uniqueValue("login");
        String password = "123456";
        LoginPageObject loginPage = createUserAndReturnToLogin(username, password);

        loginPage.authenticateWithError(username, "senha-invalida");

        assertThat(loginPage.pageErrorMessage().isEmpty()).isFalse();
        assertThat(loginPage.currentUrl()).contains("/login");
    }

    @Test
    @DisplayName("Deve exibir erro para usuário e senha inválidos")
    void shouldShowErrorForInvalidUsernameAndInvalidPassword() {
        LoginPageObject loginPage = LoginPageObject.openAt(driver);

        loginPage.authenticateWithError("usuario-inexistente", "senha-invalida");

        assertThat(loginPage.pageErrorMessage().isEmpty()).isFalse();
        assertThat(loginPage.currentUrl()).contains("/login");
    }

    @Test
    @DisplayName("Deve exibir erro para usuário com caracteres especiais")
    void shouldShowErrorForUsernameWithSpecialCharacters() {
        LoginPageObject loginPage = LoginPageObject.openAt(driver);

        loginPage.authenticateWithError("' OR '1'='1", "123456");

        assertThat(loginPage.pageErrorMessage().isEmpty()).isFalse();
        assertThat(loginPage.currentUrl()).contains("/login");
    }

    @Test
    @DisplayName("Deve exibir erro para senha inválida com caracteres especiais")
    void shouldShowErrorForInvalidPasswordWithSpecialCharacters() {
        String username = uniqueValue("login");
        LoginPageObject loginPage = createUserAndReturnToLogin(username, "123456");

        loginPage.authenticateWithError(username, "' OR '1'='1");

        assertThat(loginPage.pageErrorMessage().isEmpty()).isFalse();
        assertThat(loginPage.currentUrl()).contains("/login");
    }

    @Test
    @DisplayName("Deve redirecionar para login ao acessar rota protegida sem autenticação")
    void shouldRedirectProtectedRouteToLoginWhenUnauthenticated() {
        driver.get(BasePageObject.BASE_URL + "/dashboard");
        LoginPageObject loginPage = new LoginPageObject(driver);

        assertThat(loginPage.currentUrl()).contains("/login");
    }

    private LoginPageObject createUserAndReturnToLogin(String username, String password) {
        RegistrationPageObject registrationPage = RegistrationPageObject.openAt(driver);
        return registrationPage.registerSuccessfully(
                "Usuario Login",
                username,
                username + "@foodflow.test",
                password,
                "WAITER"
        );
    }
}
