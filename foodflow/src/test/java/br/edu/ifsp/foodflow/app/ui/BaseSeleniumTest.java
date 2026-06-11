package br.edu.ifsp.foodflow.app.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class BaseSeleniumTest {
    protected WebDriver driver;

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().setSize(new Dimension(1366, 768));
        setInitialPage();
    }

    @AfterEach
    public void tearDown() {
        if(driver != null) {
            driver.quit();
        }
    }

    protected void setInitialPage() {}

    protected String uniqueValue(String prefix) {
        return prefix + System.currentTimeMillis();
    }

    protected DashboardPageObject registerAndLoginNewWaiter() {
        String username = uniqueValue("raul.goncalves");
        String email = username + "@foodflow.test";
        String password = "123456";

        LoginPageObject loginPage = LoginPageObject.openAt(driver);
        RegistrationPageObject registrationPage = loginPage.navigateToRegistrationPage();
        loginPage = registrationPage.registerSuccessfully("Raul Souza", username, email, password, "WAITER");
        return loginPage.authenticateSuccessfully(username, password);
    }
}
