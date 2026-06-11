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
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.urlContains(REGISTER_PATH));
    }

    public void fillForm(String name, String username, String email, String password, String role) {
        driver.findElement(By.id("name")).sendKeys(name);
        driver.findElement(By.id("username")).sendKeys(username);
        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(password);
        new Select(new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("role"))))
                .selectByValue(role);
    }

    public LoginPageObject registerSuccessfully(String name, String username, String email, String password, String role){
        fillForm(name, username, email, password, role);
        WebElement submit = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(By.xpath(
                                "//button[normalize-space()='Finalizar Cadastro' or contains(normalize-space(), 'Processando')]"
                        )));
        submit.click();
        return new LoginPageObject(driver);
    }

    public RegistrationPageObject registerWithError(String name, String username, String email, String password, String role) {
        fillForm(name, username, email, password, role);
        WebElement submit = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(By.xpath(
                        "//button[normalize-space()='Finalizar Cadastro' or contains(normalize-space(), 'Processando')]"
                )));
        submit.click();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".bg-red-50 p")));
        return this;
    }

    public String pageErrorMessage() {
        return new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".bg-red-50 p")))
                .getText();
    }
}
