package br.edu.ifsp.foodflow.app.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class RegistrationPageObject extends BasePageObject{
    private static final String REGISTER_PATH = "/register";

    public RegistrationPageObject(WebDriver driver) {
        super(driver);
        waitForUrlContaining(REGISTER_PATH);
        visible(By.id("name"));
    }

    public static RegistrationPageObject openAt(WebDriver driver) {
        driver.get(BASE_URL + REGISTER_PATH);
        return new RegistrationPageObject(driver);
    }

    public void fillName(String name) {
        fill(By.id("name"), name);
    }

    public void fillUsername(String username) {
        fill(By.id("username"), username);
    }

    public void fillEmail(String email) {
        fill(By.id("email"), email);
    }

    public void fillPassword(String password) {
        fill(By.id("password"), password);
    }

    public void selectRole(String role) {
        new Select(visible(By.id("role"))).selectByValue(role);
    }

    public void fillForm(String name, String username, String email, String password, String role) {
        fillName(name);
        fillUsername(username);
        fillEmail(email);
        fillPassword(password);
        selectRole(role);
    }

    public void submit() {
        click(By.xpath("//button[normalize-space()='Finalizar Cadastro' or contains(normalize-space(), 'Processando')]"));
    }

    public LoginPageObject registerSuccessfully(String name, String username, String email, String password, String role) {
        fillForm(name, username, email, password, role);
        submit();
        return new LoginPageObject(driver);
    }

    public RegistrationPageObject registerWithError(String name, String username, String email, String password, String role) {
        fillForm(name, username, email, password, role);
        submit();
        visible(By.cssSelector(".bg-red-50 p"));
        return this;
    }

    public LoginPageObject backToLogin() {
        click(By.linkText("Voltar para o login"));
        return new LoginPageObject(driver);
    }

    public String pageErrorMessage() {
        return textOf(By.cssSelector(".bg-red-50 p"));
    }

    public boolean isSubmitBlockedByBrowserValidation() {
        return currentUrl().contains(REGISTER_PATH) && isVisible(By.id("name"));
    }
}
