package br.edu.ifsp.foodflow.app.ui;

import org.openqa.selenium.WebDriver;

public class BasePageObject {
    protected static final String BASE_URL = "https://localhost:5173";
    protected final WebDriver driver;

    public BasePageObject(WebDriver driver) {
        this.driver = driver;
    }

    public String pageTitle() {
        return driver.getTitle();
    }
}
