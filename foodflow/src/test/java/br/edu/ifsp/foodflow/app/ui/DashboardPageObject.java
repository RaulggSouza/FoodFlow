package br.edu.ifsp.foodflow.app.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class DashboardPageObject extends BasePageObject {
    private static final String DASHBOARD_PATH = "/dashboard";

    public DashboardPageObject(WebDriver driver) {
        super(driver);
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.urlContains(DASHBOARD_PATH));
    }

    public void filterOccupiedTables() {
        WebElement occupiedTables = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(By.xpath(
                        "//button[normalize-space()='Ocupada']"
                )));
        occupiedTables.click();
    }

    public void openTableModal(int tableNumber) {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable((tableCard(tableNumber)))).click();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                        "//h3[contains(normalize-space(), 'Abrir Mesa " + tableNumber + "')]"
                )));
    }

    public OrdersPageObject confirmOpenOrder() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(By.xpath(
                        "//button[normalize-space()='Sim, Abrir Comanda']"
                ))).click();
        return new OrdersPageObject(driver);
    }

    public DashboardPageObject cancelOpenOrder() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(By.xpath(
                        "//button[normalize-space()='Cancelar']"
                ))).click();
        return this;
    }

    public OrdersPageObject openOrderForAvailableTable(int tableNumber) {
        openTableModal(tableNumber);
        return confirmOpenOrder();
    }

    public OrdersPageObject navigateToOrders() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(By.linkText("Comandas"))).click();
        return new OrdersPageObject(driver);
    }

    public LoginPageObject logout() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(By.xpath(
                        "//button[.//span[normalize-space()='Sair']]"
                ))).click();
        return new LoginPageObject(driver);
    }

    private By tableCard(int tableNumber) {
        return By.xpath("//button[.//span[normalize-space()='#" + tableNumber + "']]");
    }
}
