package br.edu.ifsp.foodflow.app.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPageObject extends BasePageObject {
    private static final String LOGIN_PATH = "/login";

    public LoginPageObject(WebDriver driver) {
        super(driver);
    }

    public void authenticate(String username, String password) {
        driver.findElement(By.id("username")).sendKeys(username);
        driver.findElement(By.id("password")).sendKeys(password);
        WebElement submit = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(By.xpath(
                        "//button[normalize-space()='Entrar no sistema' or contains(normalize-space(), 'Entrando')]"
                )));
        submit.click();
    }

    public DashboardPageObject authenticateSuccessfully(String username, String password) {
        authenticate(username, password);
        return new DashboardPageObject(driver);
    }

    public LoginPageObject authenticateWithError(String username, String password) {
        authenticate(username, password);
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".bg-red-50 p")));
        return this;
    }

    public String pageErrorMessage() {
        return new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".bg-red-50 p")))
                .getText();
    }

    public RegistrationPageObject navigateToRegistrationPage() {
        WebElement registrationLink = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(By.linkText("Solicite seu cadastro")));
        registrationLink.click();
        return new RegistrationPageObject(driver);
    }
}
