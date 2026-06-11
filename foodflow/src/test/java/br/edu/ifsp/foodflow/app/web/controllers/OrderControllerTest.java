package br.edu.ifsp.foodflow.app.web.controllers;

import br.edu.ifsp.foodflow.app.domain.addOn.AddOn;
import br.edu.ifsp.foodflow.app.domain.addOn.AddOnRepository;
import br.edu.ifsp.foodflow.app.domain.menuItem.MenuItem;
import br.edu.ifsp.foodflow.app.domain.menuItem.MenuItemRepository;
import br.edu.ifsp.foodflow.app.domain.order.Order;
import br.edu.ifsp.foodflow.app.domain.order.OrderRepository;
import br.edu.ifsp.foodflow.app.domain.table.Table;
import br.edu.ifsp.foodflow.app.domain.table.TableRepository;
import br.edu.ifsp.foodflow.app.web.utils.EntityBuilder;
import br.edu.ifsp.foodflow.app.web.SecuredRoutesControllerTest;
import io.restassured.filter.log.LogDetail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;

public class OrderControllerTest extends SecuredRoutesControllerTest {
    @Autowired
    private TableRepository tableRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private MenuItemRepository menuItemRepository;
    @Autowired
    private AddOnRepository addOnRepository;

    private Table table;

    @BeforeEach
    void setUp() {
        table = tableRepository.save(EntityBuilder.createRandomTable());
    }

    @Nested
    @DisplayName("Open order by table tests (/orders/{tableId}/open)")
    class OpenOrderByTableTests {
        @Test
        @DisplayName("Should open order returning 201 with valid table and user")
        void shouldOpenOrderReturning201WithValidTableAndUser() {
            var payload = Map.of("userId", authenticatedUser.getId().toString());

            givenAuthenticated()
                    .body(payload)
                    .when()
                    .post("/orders/{tableId}/open", table.getTableNumber())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(201)
                    .body("orderId", notNullValue())
                    .body("tableNumber", equalTo(table.getTableNumber()))
                    .body("createdAt", notNullValue());
        }

        @Test
        @DisplayName("Should reject open order returning 404 when table does not exist")
        void shouldRejectOpenOrderReturning404WhenTableDoesNotExist() {
            var payload = Map.of("userId", authenticatedUser.getId().toString());

            givenAuthenticated()
                    .body(payload)
                    .when()
                    .post("/orders/{tableId}/open", Integer.MAX_VALUE)
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(404);
        }

        @Test
        @DisplayName("Should reject open order returning 404 when user does not exist")
        void shouldRejectOpenOrderReturning404WhenUserDoesNotExist() {
            var payload = Map.of("userId", UUID.randomUUID().toString());

            givenAuthenticated()
                    .body(payload)
                    .when()
                    .post("/orders/{tableId}/open", table.getTableNumber())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(404);
        }

        @Test
        @DisplayName("Should return 500 when trying to duplicate active order")
        void shouldReturn500WhenTryingToDuplicateActiveOrder() {
            var payload = Map.of("userId", authenticatedUser.getId().toString());

            givenAuthenticated()
                    .body(payload)
                    .post("/orders/{tableId}/open", table.getTableNumber())
                    .then()
                    .statusCode(201);

            givenAuthenticated()
                    .body(payload)
                    .when()
                    .post("/orders/{tableId}/open", table.getTableNumber())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(500);
        }

        @Test
        @DisplayName("Should return 500 for opening new table command with null userId in payload")
        void shouldReturn500ForOpeningNewTableCommandWithNullUserIdInPayload() {
            givenAuthenticated()
                    .body("{\"userId\": null}")
                    .when()
                    .post("/orders/{tableId}/open", table.getTableNumber())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(500);
        }

        @ParameterizedTest(name = "Returning 500 for route /order/{0}/open")
        @NullSource
        @ValueSource(strings = {"-1", "0", " "})
        @DisplayName("Should return 500 for opening new table command with non-integer table number in route")
        void shouldReturn500ForOpeningNewTableCommandWithNonIntegerTableNumberInRoute(String invalidTableNumber) {
            String route = String.format("/orders/%s/open", invalidTableNumber);
            var bodyMap = Map.of("userId", authenticatedUser.getId().toString());

            givenAuthenticated()
                    .body(bodyMap)
                    .when()
                    .post(route)
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY).statusCode(500);
        }

        @ParameterizedTest(name = "Returning 500 for route /order/{0}/open")
        @ValueSource(ints = {-1, 0})
        @DisplayName("Should return 500 for opening new table command with non-positive table number in route")
        void shouldReturn500ForOpeningNewTableCommandWithNonPositiveTableNumberInRoute(int invalidTableNumber) {
            String route = String.format("/orders/%d/open", invalidTableNumber);
            var bodyMap = Map.of("userId", authenticatedUser.getId().toString());

            givenAuthenticated()
                    .body(bodyMap)
                    .when()
                    .post(route)
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY).statusCode(500);
        }
    }

    @Nested
    @DisplayName("Add items in order tests (/orders/{orderId}/items)")
    class AddItemsInOrderTests {
        @Test
        @DisplayName("Should add item returning 201 with item and add ons")
        void shouldAddItemReturning201WithItemAndAddOns() {
            Order order = orderRepository.save(EntityBuilder.createRandomOrder(table, authenticatedUser));
            MenuItem menuItem = menuItemRepository.save(EntityBuilder.createRandomMenuItem(20));
            AddOn addOn = addOnRepository.save(EntityBuilder.createRandomAddOn(4.5));

            var payload = Map.of(
                    "menuItemId", menuItem.getId().toString(),
                    "waiterId", authenticatedUser.getId().toString(),
                    "addOnIds", List.of(addOn.getId().toString()),
                    "observations", "No onion"
            );

            givenAuthenticated()
                    .body(payload)
                    .when()
                    .post("/orders/{orderId}/items", order.getId())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(201)
                    .body("orderId", equalTo(order.getId().toString()))
                    .body("tableNumber", equalTo(table.getTableNumber()))
                    .body("active", equalTo(true))
                    .body("total", equalTo(24.5f));
        }

        @ParameterizedTest(name = "Invalid add item payload: {0}")
        @MethodSource("invalidAddItemPayloads")
        @DisplayName("Should reject add item returning 400 with required fields missing")
        void shouldRejectAddItemReturning400WithRequiredFieldsMissing(String scenario, Map<String, Object> payload) {
            Order order = orderRepository.save(EntityBuilder.createRandomOrder(table, authenticatedUser));

            givenAuthenticated()
                    .body(payload)
                    .when()
                    .post("/orders/{orderId}/items", order.getId())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(400);
        }

        @Test
        @DisplayName("Should reject add item returning 409 when order is closed")
        void shouldRejectAddItemReturning409WhenOrderIsClosed() {
            Order order = EntityBuilder.createRandomOrder(table, authenticatedUser);
            order.markAsClosed();

            Order savedOrder = orderRepository.save(order);

            MenuItem menuItem = menuItemRepository.save(EntityBuilder.createRandomMenuItem(30.0));
            var payload = Map.of(
                    "menuItemId", menuItem.getId().toString(),
                    "waiterId", authenticatedUser.getId().toString()
            );

            givenAuthenticated()
                    .body(payload)
                    .when()
                    .post("/orders/{orderId}/items", savedOrder.getId())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(409);
        }

        @Test
        @DisplayName("Should reject add item returning 422 when menu item is unavailable")
        void shouldRejectAddItemReturning422WhenMenuItemIsUnavailable() {
            Order order = orderRepository.save(EntityBuilder.createRandomOrder(table, authenticatedUser));
            MenuItem menuItem = new MenuItem("Burger", "Unavailable item", 35.90, 0);
            MenuItem unavailableItem = menuItemRepository.save(menuItem);
            var payload = Map.of("menuItemId", unavailableItem.getId().toString(), "waiterId", authenticatedUser.getId().toString());

            givenAuthenticated()
                    .body(payload)
                    .when()
                    .post("/orders/{orderId}/items", order.getId())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(422);
        }

        @Test
        @DisplayName("Should reject add item returning 404 when waiter does not exist")
        void shouldRejectAddItemReturning404WhenWaiterDoesNotExist() {
            Order order = orderRepository.save(EntityBuilder.createRandomOrder(table, authenticatedUser));
            MenuItem menuItem = menuItemRepository.save(EntityBuilder.createRandomMenuItem(35.0));

            var payload = Map.of(
                    "menuItemId", menuItem.getId().toString(),
                    "waiterId", UUID.randomUUID().toString()
            );

            givenAuthenticated()
                    .body(payload)
                    .when()
                    .post("/orders/{orderId}/items", order.getId())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(404);
        }

        static Stream<Arguments> invalidAddItemPayloads() {
            return Stream.of(
                    Arguments.of("missing menuItemId", Map.of("waiterId", UUID.randomUUID().toString())),
                    Arguments.of("missing waiterId", Map.of("menuItemId", UUID.randomUUID().toString()))
            );
        }
    }

    @Nested
    @DisplayName("Close order command (/orders/{orderId}/close")
    class CloseOrderCommandTests {
        @ParameterizedTest(name = "Close order people boundary: {0}")
        @ValueSource(ints = {0, -1})
        @DisplayName("Should reject close order returning 400 with invalid number of people")
        void shouldRejectCloseOrderReturning400WithInvalidNumberOfPeople(int numberOfPeople) {
            Order order = orderRepository.save(EntityBuilder.createRandomOrder(table, authenticatedUser));

            givenAuthenticated()
                    .body(Map.of("numberOfPeople", numberOfPeople))
                    .when()
                    .post("/orders/{orderId}/close", order.getId())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(400);
        }

        @Test
        @DisplayName("Should reject close order returning 422 when order has no items")
        void shouldRejectCloseOrderReturning422WhenOrderHasNoItems() {
            Order order = orderRepository.save(EntityBuilder.createRandomOrder(table, authenticatedUser));

            givenAuthenticated()
                    .body(Map.of("numberOfPeople", 1))
                    .when()
                    .post("/orders/{orderId}/close", order.getId())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(422);
        }

        @ParameterizedTest(name = "Discount {1} from total ${0}")
        @MethodSource("discountBoundaries")
        @DisplayName("Should close order returning 200 with expected discount boundary")
        void shouldCloseOrderReturning200WithExpectedDiscountBoundary(double itemPrice, double expectedDiscount) {
            Order order = orderRepository.save(EntityBuilder.createRandomOrder(table, authenticatedUser));
            MenuItem boundaryItem = new MenuItem("Boundary item", "Discount boundary", itemPrice, 1);
            MenuItem menuItem = menuItemRepository.save(boundaryItem);
            addItem(order.getId(), menuItem.getId(), authenticatedUser.getId());

            givenAuthenticated()
                    .body(Map.of("numberOfPeople", 2))
                    .when()
                    .post("/orders/{orderId}/close", order.getId())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(200)
                    .body("orderId", equalTo(order.getId().toString()))
                    .body("discountPercentage", equalTo((float) expectedDiscount));
        }

        static Stream<Arguments> discountBoundaries() {
            return Stream.of(
                    Arguments.of(99.99, 0.0),
                    Arguments.of(100.00, 0.05),
                    Arguments.of(199.99, 0.05),
                    Arguments.of(200.00, 0.10),
                    Arguments.of(249.99, 0.10),
                    Arguments.of(250.00, 0.20)
            );
        }
    }

    @Nested
    @DisplayName("Advance order status (/orders/{orderId}/advance-status)")
    class AdvanceOrderStatusTests {
        @Test
        @DisplayName("Should advance item status returning 200 from pending to preparation")
        void shouldAdvanceItemStatusReturning200FromPendingToPreparation() {
            Order order = orderRepository.save(EntityBuilder.createRandomOrder(table, authenticatedUser));
            MenuItem menuItem = menuItemRepository.save(new MenuItem("Burger", "Valid item", 35.90, 3));
            UUID itemId = addItemAndReturnItemId(order.getId(), table.getTableNumber(), menuItem.getId(), authenticatedUser.getId());

            givenAuthenticated()
                    .body(Map.of("itemId", itemId.toString()))
                    .when()
                    .post("/orders/{orderId}/advance-status", order.getId())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(200)
                    .body("itemId", equalTo(itemId.toString()))
                    .body("orderId", equalTo(order.getId().toString()))
                    .body("status", equalTo("PREPARATION"));
        }

        @Test
        @DisplayName("Should reject advance item status returning 422 when item is already finished")
        void shouldRejectAdvanceItemStatusReturning422WhenItemIsAlreadyFinished() {
            Order order = orderRepository.save(EntityBuilder.createRandomOrder(table, authenticatedUser));
            MenuItem menuItem = menuItemRepository.save(new MenuItem("Burger", "Valid item", 35.90, 3));
            UUID itemId = addItemAndReturnItemId(order.getId(), table.getTableNumber(), menuItem.getId(), authenticatedUser.getId());
            givenAuthenticated().body(Map.of("itemId", itemId.toString())).post("/orders/{orderId}/advance-status", order.getId()).then().statusCode(200);
            givenAuthenticated().body(Map.of("itemId", itemId.toString())).post("/orders/{orderId}/advance-status", order.getId()).then().statusCode(200);

            givenAuthenticated()
                    .body(Map.of("itemId", itemId.toString()))
                    .when()
                    .post("/orders/{orderId}/advance-status", order.getId())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(422);
        }

        @Test
        @DisplayName("Should reject advance item status returning 404 when item is not in order")
        void shouldRejectAdvanceItemStatusReturning404WhenItemIsNotInOrder() {
            Order order = orderRepository.save(EntityBuilder.createRandomOrder(table, authenticatedUser));

            givenAuthenticated()
                    .body(Map.of("itemId", UUID.randomUUID().toString()))
                    .when()
                    .post("/orders/{orderId}/advance-status", order.getId())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(404);
        }
    }

    @Nested
    @DisplayName("Delete order item (/orders/{orderId}/items/{itemId})")
    class DeleteOrderItemTests {
        @Test
        @DisplayName("Should reject remove item returning 400 when item id is missing")
        void shouldRejectRemoveItemReturning400WhenItemIdIsMissing() {
            Order order = orderRepository.save(EntityBuilder.createRandomOrder(table, authenticatedUser));

            givenAuthenticated()
                    .body("{}")
                    .when()
                    .delete("/orders/{orderId}/items", order.getId())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(400);
        }

        @Test
        @DisplayName("Should expose remove item from another order bug returning 200")
        void shouldExposeRemoveItemFromAnotherOrderBugReturning200() {
            Table anotherTable = tableRepository.save(EntityBuilder.createRandomTable());
            Order firstOrder = orderRepository.save(EntityBuilder.createRandomOrder(table, authenticatedUser));
            Order secondOrder = orderRepository.save(EntityBuilder.createRandomOrder(anotherTable, authenticatedUser));
            MenuItem menuItem = menuItemRepository.save(EntityBuilder.createRandomMenuItem(35.0));
            UUID secondOrderItemId = addItemAndReturnItemId(
                    secondOrder.getId(),
                    anotherTable.getTableNumber(),
                    menuItem.getId(),
                    authenticatedUser.getId()
            );

            givenAuthenticated()
                    .body(Map.of("orderItemId", secondOrderItemId.toString()))
                    .when()
                    .delete("/orders/{orderId}/items", firstOrder.getId())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(200);
        }
    }

    @Nested
    @DisplayName("Get order by table (/orders/tables/{tableId}/order)")
    class GetOrderByTableTests {
        @Test
        @DisplayName("Should get order by table returning 200 with active order details")
        void shouldGetOrderByTableReturning200WithActiveOrderDetails() {
            Order order = orderRepository.save(EntityBuilder.createRandomOrder(table, authenticatedUser));

            givenAuthenticated()
                    .when()
                    .get("/orders/tables/{tableId}/order", table.getTableNumber())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(200)
                    .body("orderId", equalTo(order.getId().toString()))
                    .body("tableNumber", equalTo(table.getTableNumber()))
                    .body("active", equalTo(true))
                    .body("items", hasSize(0));
        }

        @Test
        @DisplayName("Should reject get order by table returning 404 when no active order exists")
        void shouldRejectGetOrderByTableReturning404WhenNoActiveOrderExists() {
            givenAuthenticated()
                    .when()
                    .get("/orders/tables/{tableId}/order", table.getTableNumber())
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(404);
        }
    }

    @Nested
    @DisplayName("List orders (/orders)")
    class ListOrdersTests {
        @Test
        @DisplayName("Should list active orders returning 200")
        void shouldListActiveOrdersReturning200() {
            Order order = orderRepository.save(EntityBuilder.createRandomOrder(table, authenticatedUser));

            givenAuthenticated()
                    .when()
                    .get("/orders")
                    .then()
                    .log()
                    .ifValidationFails(LogDetail.BODY)
                    .statusCode(200)
                    .body("find { it.orderId == '" + order.getId() + "' }.tableNumber", equalTo(table.getTableNumber()));
        }
    }

    private void addItem(UUID orderId, UUID menuItemId, UUID waiterId) {
        var payload = Map.of("menuItemId", menuItemId.toString(), "waiterId", waiterId.toString());
        givenAuthenticated()
                .body(payload)
                .post("/orders/{orderId}/items", orderId)
                .then()
                .statusCode(201);
    }

    private UUID addItemAndReturnItemId(UUID orderId, int tableNumber, UUID menuItemId, UUID waiterId) {
        addItem(orderId, menuItemId, waiterId);
        String itemId = givenAuthenticated()
                .get("/orders/tables/{tableId}/order", tableNumber)
                .then()
                .statusCode(200)
                .extract()
                .path("items[0].id");

        return UUID.fromString(itemId);
    }
}
