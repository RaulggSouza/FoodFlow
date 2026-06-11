package br.edu.ifsp.foodflow.app.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class OrdersPageObject extends BasePageObject{
    private static final String ORDERS_PATH = "/orders";

    public OrdersPageObject(WebDriver driver) {
        super(driver);
        waitForUrlContaining(ORDERS_PATH);
        visible(By.xpath("//h1[normalize-space()='Comandas Ativas']"));
    }

    public static OrdersPageObject openAt(WebDriver driver) {
        driver.get(BASE_URL + ORDERS_PATH);
        return new OrdersPageObject(driver);
    }

    public DashboardPageObject navigateToDashboard() {
        click(By.linkText("Mesas"));
        return new DashboardPageObject(driver);
    }

    public LoginPageObject logout() {
        click(By.xpath("//button[.//span[normalize-space()='Sair']]"));
        return new LoginPageObject(driver);
    }

    public void searchOrder(String text) {
        fill(By.xpath("//input[contains(@placeholder, 'Mesa ou gar')]"), text);
    }

    public boolean hasNoActiveOrders() {
        return isVisible(By.xpath("//h3[normalize-space()='Nenhuma comanda ativa']"));
    }

    public DashboardPageObject goToTablesFromEmptyState() {
        click(By.xpath("//button[normalize-space()='Ir para Mesas']"));
        return new DashboardPageObject(driver);
    }

    public boolean hasOrderForTable(int tableNumber) {
        return isVisible(orderCard(tableNumber));
    }

    public String totalForTable(int tableNumber) {
        return textOf(By.xpath(orderCardXpath(tableNumber) + "//p[contains(normalize-space(), 'R$')]"));
    }

    public void openAddItemModal(int tableNumber) {
        click(By.xpath(orderCardXpath(tableNumber) + "//button[contains(normalize-space(), 'Adicionar Item')]"));
        visible(By.xpath("//h3[normalize-space()='Adicionar Item']"));
    }

    public void searchMenuItem(String text) {
        fill(By.xpath("//input[contains(@placeholder, 'Pesquise')]"), text);
    }

    public void selectMenuItem(String itemName) {
        click(By.xpath("//button[.//p[normalize-space()='" + itemName + "']]"));
    }

    public void selectAddOn(String addOnName) {
        click(By.xpath("//button[.//span[normalize-space()='" + addOnName + "']]"));
    }

    public void fillObservations(String observations) {
        fill(By.cssSelector("textarea"), observations);
    }

    public OrdersPageObject launchItem() {
        click(By.xpath("//button[contains(normalize-space(), 'Lan') and contains(normalize-space(), 'Comanda')]"));
        invisible(By.xpath("//h3[normalize-space()='Adicionar Item']"));
        visible(By.xpath("//h1[normalize-space()='Comandas Ativas']"));
        return this;
    }

    public OrdersPageObject addItemToOrder(int tableNumber, String itemName) {
        openAddItemModal(tableNumber);
        searchMenuItem(itemName);
        selectMenuItem(itemName);
        return launchItem();
    }

    public OrdersPageObject addItemToOrder(int tableNumber, String itemName, String observations, String... addOns) {
        openAddItemModal(tableNumber);
        searchMenuItem(itemName);
        selectMenuItem(itemName);
        for (String addOn : addOns) {
            selectAddOn(addOn);
        }
        fillObservations(observations);
        return launchItem();
    }

    public void openDetails(int tableNumber) {
        click(By.xpath(orderCardXpath(tableNumber) + "//button[contains(normalize-space(), 'Detalhes')]"));
        visible(By.xpath("//h3[normalize-space()='Detalhes da Comanda']"));
    }

    public String detailsTotal() {
        return textOf(By.xpath("//div[.//span[normalize-space()='Total']]//span[contains(normalize-space(), 'R$')]"));
    }

    public void closeDetails() {
        click(By.xpath("//h3[normalize-space()='Detalhes da Comanda']/ancestor::div[contains(@class, 'bg-white')]//button[.//*[name()='svg']]"));
        visible(By.xpath("//h1[normalize-space()='Comandas Ativas']"));
    }

    public OrdersPageObject advanceFirstPendingItem(int tableNumber) {
        By pendingAction = pendingAction(tableNumber);
        click(pendingAction);
        invisible(pendingAction);
        return this;
    }

    public OrdersPageObject markFirstPreparingItemAsReady(int tableNumber) {
        click(preparingAction(tableNumber));
        return this;
    }

    public boolean hasPendingAction(int tableNumber) {
        return isVisible(pendingAction(tableNumber));
    }

    public boolean hasPreparingAction(int tableNumber) {
        return isVisible(preparingAction(tableNumber));
    }

    public void requestRemoveFirstRemovableItem(int tableNumber) {
        click(By.xpath(orderCardXpath(tableNumber) + "//button[@title='Remover item' and not(@disabled)]"));
        visible(By.xpath("//h2[normalize-space()='Remover item']"));
    }

    public OrdersPageObject confirmRemoveItem() {
        click(By.xpath("//button[normalize-space()='Remover']"));
        visible(By.xpath("//h2[normalize-space()='Item removido']"));
        click(By.xpath("//button[normalize-space()='Ok']"));
        visible(By.xpath("//h1[normalize-space()='Comandas Ativas']"));
        return this;
    }

    public OrdersPageObject cancelRemoveItem() {
        click(By.xpath("//button[normalize-space()='Cancelar']"));
        visible(By.xpath("//h1[normalize-space()='Comandas Ativas']"));
        return this;
    }

    public boolean hasBlockedRemoveButton(int tableNumber) {
        return driver.findElements(By.xpath(orderCardXpath(tableNumber) + "//button[@disabled]"))
                .stream()
                .anyMatch(this::isBlockedRemoveButton);
    }

    public boolean hasAnyBlockedRemoveButton() {
        return driver.findElements(By.xpath("//button[@disabled]"))
                .stream()
                .anyMatch(this::isBlockedRemoveButton);
    }

    public void openCloseOrderModal(int tableNumber) {
        click(By.xpath(orderCardXpath(tableNumber) + "//button[normalize-space()='Fechar comanda']"));
        visible(By.xpath("//h2[normalize-space()='Fechar comanda']"));
    }

    public void fillPeopleCount(int peopleCount) {
        fill(By.cssSelector("input[type='number']"), String.valueOf(peopleCount));
    }

    public OrdersPageObject confirmCloseOrderSuccessfully() {
        click(By.xpath("//button[normalize-space()='Confirmar']"));
        visible(By.xpath("//h2[normalize-space()='Comanda encerrada']"));
        return this;
    }

    public OrdersPageObject closeOrderSuccessfully(int tableNumber, int peopleCount) {
        openCloseOrderModal(tableNumber);
        fillPeopleCount(peopleCount);
        return confirmCloseOrderSuccessfully();
    }

    public OrdersPageObject finishCloseSuccessModal() {
        click(By.xpath("//button[normalize-space()='Finalizar']"));
        visible(By.xpath("//h1[normalize-space()='Comandas Ativas']"));
        return this;
    }

    public boolean isCloseBlockedByPeopleCountValidation() {
        return isVisible(By.xpath("//h2[normalize-space()='Fechar comanda']"))
                && !visible(By.xpath("//button[normalize-space()='Confirmar']")).isEnabled();
    }

    public OrdersPageObject cancelCloseOrder() {
        click(By.xpath("//button[normalize-space()='Cancelar']"));
        visible(By.xpath("//h1[normalize-space()='Comandas Ativas']"));
        return this;
    }

    private By orderCard(int tableNumber) {
        return By.xpath(orderCardXpath(tableNumber));
    }

    private String orderCardXpath(int tableNumber) {
        return "//div[contains(@class, 'bg-white') and contains(@class, 'rounded-3xl') and .//p[normalize-space()='Mesa'] and .//div[normalize-space()='" + tableNumber + "']]";
    }

    private By pendingAction(int tableNumber) {
        return By.xpath(orderCardXpath(tableNumber) + "//button[normalize-space()='Iniciar preparo']");
    }

    private By preparingAction(int tableNumber) {
        return By.xpath(orderCardXpath(tableNumber) + "//button[normalize-space()='Marcar como pronto']");
    }

    private boolean isBlockedRemoveButton(WebElement button) {
        String title = button.getAttribute("title");
        return title != null && title.toLowerCase().contains("item");
    }
}
