package br.edu.ifsp.foodflow.app.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class DashboardPageObject extends BasePageObject {
    private static final String DASHBOARD_PATH = "/dashboard";

    public DashboardPageObject(WebDriver driver) {
        super(driver);
        waitForUrlContaining(DASHBOARD_PATH);
        visible(By.xpath("//h1[contains(normalize-space(), 'Vis') and contains(normalize-space(), 'Geral')]"));
    }

    public static DashboardPageObject openAt(WebDriver driver) {
        driver.get(BASE_URL + DASHBOARD_PATH);
        return new DashboardPageObject(driver);
    }

    public void filterAvailableTables() {
        click(By.xpath("//button[normalize-space()='Livre']"));
    }

    public void filterOccupiedTables() {
        click(By.xpath("//button[normalize-space()='Ocupada']"));
    }

    public void openTableModal(int tableNumber) {
        click(tableCard(tableNumber));
        visible(By.xpath("//h3[contains(normalize-space(), 'Abrir Mesa " + tableNumber + "')]"));
    }

    public OrdersPageObject confirmOpenOrder() {
        click(By.xpath("//button[normalize-space()='Sim, Abrir Comanda']"));
        return new OrdersPageObject(driver);
    }

    public DashboardPageObject cancelOpenOrder() {
        click(By.xpath("//button[normalize-space()='Cancelar']"));
        return this;
    }

    public OrdersPageObject openOrderForAvailableTable(int tableNumber) {
        openTableModal(tableNumber);
        return confirmOpenOrder();
    }

    public OrdersPageObject navigateToOrders() {
        click(By.linkText("Comandas"));
        return new OrdersPageObject(driver);
    }

    public LoginPageObject logout() {
        click(By.xpath("//button[.//span[normalize-space()='Sair']]"));
        return new LoginPageObject(driver);
    }

    public boolean hasTable(int tableNumber) {
        return isVisible(tableCard(tableNumber));
    }

    public boolean isTableEnabled(int tableNumber) {
        return visible(tableCard(tableNumber)).isEnabled();
    }

    public boolean hasAnyTableVisible() {
        return !driver.findElements(By.xpath("//button[.//span[starts-with(normalize-space(), '#')]]")).isEmpty();
    }

    public int firstAvailableTableNumber() {
        return driver.findElements(By.xpath("//button[.//span[starts-with(normalize-space(), '#')]]"))
                .stream()
                .filter(WebElement::isEnabled)
                .map(this::tableNumberOf)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No available table found"));
    }

    private By tableCard(int tableNumber) {
        return By.xpath(tableCardXpath(tableNumber));
    }

    private String tableCardXpath(int tableNumber) {
        return "//button[.//span[normalize-space()='#" + tableNumber + "']]";
    }

    private int tableNumberOf(WebElement tableCard) {
        String text = tableCard.findElement(By.xpath(".//span[starts-with(normalize-space(), '#')]")).getText();
        return Integer.parseInt(text.replace("#", "").trim());
    }
}
