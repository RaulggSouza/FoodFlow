package br.edu.ifsp.foodflow.app.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


@Tag("UI")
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
}
