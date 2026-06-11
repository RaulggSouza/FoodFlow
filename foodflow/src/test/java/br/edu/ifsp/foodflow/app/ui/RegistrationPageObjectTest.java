package br.edu.ifsp.foodflow.app.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("UiTest")
public class RegistrationPageObjectTest extends BaseSeleniumTest {

    @Test
    @DisplayName("Deve cadastrar usuário com informações válidas")
    void shouldRegisterUserWithValidInformation() {
        String username = uniqueValue("register");
        RegistrationPageObject registrationPage = RegistrationPageObject.openAt(driver);

        LoginPageObject loginPage = registrationPage.registerSuccessfully(
                "Usuario Valido",
                username,
                username + "@foodflow.test",
                "123456",
                "WAITER"
        );

        assertThat(loginPage.currentUrl()).contains("/login");
    }

    @Test
    @DisplayName("Deve bloquear cadastro com nome vazio")
    void shouldBlockRegistrationWithEmptyName() {
        RegistrationPageObject registrationPage = RegistrationPageObject.openAt(driver);

        String username = uniqueValue("emptyname");
        registrationPage.fillForm("", username, username + "@foodflow.test", "123456", "WAITER");
        registrationPage.submit();

        assertThat(registrationPage.isSubmitBlockedByBrowserValidation()).isTrue();
    }

    @Test
    @DisplayName("Deve bloquear cadastro com usuário vazio")
    void shouldBlockRegistrationWithEmptyUsername() {
        RegistrationPageObject registrationPage = RegistrationPageObject.openAt(driver);

        String username = uniqueValue("emptyusername");
        registrationPage.fillForm("Usuario Sem Username", "", username + "@foodflow.test", "123456", "WAITER");
        registrationPage.submit();

        assertThat(registrationPage.isSubmitBlockedByBrowserValidation()).isTrue();
    }

    @Test
    @DisplayName("Deve bloquear cadastro com e-mail vazio")
    void shouldBlockRegistrationWithEmptyEmail() {
        RegistrationPageObject registrationPage = RegistrationPageObject.openAt(driver);

        registrationPage.fillForm("Usuario Sem Email", uniqueValue("emptyemail"), "", "123456", "WAITER");
        registrationPage.submit();

        assertThat(registrationPage.isSubmitBlockedByBrowserValidation()).isTrue();
    }

    @Test
    @DisplayName("Deve bloquear cadastro com e-mail inválido")
    void shouldBlockRegistrationWithInvalidEmail() {
        RegistrationPageObject registrationPage = RegistrationPageObject.openAt(driver);

        registrationPage.fillForm("Usuario Email", uniqueValue("email"), "email-invalido", "123456", "WAITER");
        registrationPage.submit();

        assertThat(registrationPage.isSubmitBlockedByBrowserValidation()).isTrue();
    }

    @Test
    @DisplayName("Deve bloquear cadastro com senha vazia")
    void shouldBlockRegistrationWithEmptyPassword() {
        RegistrationPageObject registrationPage = RegistrationPageObject.openAt(driver);

        String username = uniqueValue("emptypassword");
        registrationPage.fillForm("Usuario Sem Senha", username, username + "@foodflow.test", "", "WAITER");
        registrationPage.submit();

        assertThat(registrationPage.isSubmitBlockedByBrowserValidation()).isTrue();
    }

    @Test
    @DisplayName("Deve exibir erro ao cadastrar usuário repetido")
    void shouldShowErrorWhenUsernameAlreadyExists() {
        String username = uniqueValue("duplicate");
        RegistrationPageObject registrationPage = RegistrationPageObject.openAt(driver);
        LoginPageObject loginPage = registrationPage.registerSuccessfully(
                "Usuario Duplicado",
                username,
                username + "@foodflow.test",
                "123456",
                "WAITER"
        );

        registrationPage = loginPage.navigateToRegistrationPage();
        registrationPage.registerWithError(
                "Usuario Duplicado Dois",
                username,
                username + "2@foodflow.test",
                "123456",
                "WAITER"
        );


        assertThat(loginPage.pageErrorMessage().isEmpty()).isFalse();
        assertThat(loginPage.currentUrl()).contains("/register");
    }
}
