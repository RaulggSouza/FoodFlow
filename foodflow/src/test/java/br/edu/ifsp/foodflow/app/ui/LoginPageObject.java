package br.edu.ifsp.foodflow.app.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPageObject extends BasePageObject {
    private static final String LOGIN_PATH = "/login";

    public LoginPageObject(WebDriver driver) {
        super(driver);
        waitForUrlContaining(LOGIN_PATH);
        visible(By.id("username"));
    }

    public static LoginPageObject openAt(WebDriver driver) {
        driver.get(BASE_URL + LOGIN_PATH);
        return new LoginPageObject(driver);
    }

    public void fillUsername(String username) {
        fill(By.id("username"), username);
    }

    public void fillPassword(String password) {
        fill(By.id("password"), password);
    }

    public void submit() {
        click(By.xpath("//button[normalize-space()='Entrar no sistema' or contains(normalize-space(), 'Entrando')]"));
    }

    public DashboardPageObject authenticateSuccessfully(String username, String password) {
        authenticate(username, password);
        return new DashboardPageObject(driver);
    }

    public LoginPageObject authenticateWithError(String username, String password) {
        authenticate(username, password);
        visible(By.cssSelector(".bg-red-50 p"));
        return this;
    }

    public void authenticate(String username, String password) {
        fillUsername(username);
        fillPassword(password);
        submit();
    }

    public RegistrationPageObject navigateToRegistrationPage() {
        click(By.linkText("Solicite seu cadastro"));
        return new RegistrationPageObject(driver);
    }

    public String pageErrorMessage() {
        return textOf(By.cssSelector(".bg-red-50 p"));
    }

    public boolean isSubmitBlockedByBrowserValidation() {
        return currentUrl().contains(LOGIN_PATH) && isVisible(By.id("username"));
    }
}
