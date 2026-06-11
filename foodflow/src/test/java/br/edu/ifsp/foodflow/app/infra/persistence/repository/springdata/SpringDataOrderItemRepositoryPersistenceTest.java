package br.edu.ifsp.foodflow.app.infra.persistence.repository.springdata;

import br.edu.ifsp.foodflow.app.domain.orderItem.OrderItemStatus;
import br.edu.ifsp.foodflow.app.domain.table.TableStatus;
import br.edu.ifsp.foodflow.app.domain.user.UserRole;
import br.edu.ifsp.foodflow.app.infra.persistence.entity.AddOnJpaEntity;
import br.edu.ifsp.foodflow.app.infra.persistence.entity.MenuItemJpaEntity;
import br.edu.ifsp.foodflow.app.infra.persistence.entity.OrderItemJpaEntity;
import br.edu.ifsp.foodflow.app.infra.persistence.entity.OrderJpaEntity;
import br.edu.ifsp.foodflow.app.infra.persistence.entity.TableJpaEntity;
import br.edu.ifsp.foodflow.app.infra.persistence.entity.UserJpaEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
@Tag("PersistenceTest")
@Tag("IntegrationTest")
class SpringDataOrderItemRepositoryPersistenceTest {

    private static final AtomicInteger TABLE_NUMBER_SEQUENCE = new AtomicInteger(20_000);

    @Autowired
    private SpringDataOrderItemRepository sut;

    @Autowired
    private SpringDataOrderRepository orderRepository;

    @Autowired
    private SpringDataTableRepository tableRepository;

    @Autowired
    private SpringDataUserRepository userRepository;

    @Autowired
    private SpringDataMenuItemRepository menuItemRepository;

    @Autowired
    private SpringDataAddOnRepository addOnRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    private UserJpaEntity saveUser() {
        String suffix = UUID.randomUUID().toString();
        return userRepository.save(new UserJpaEntity(
                null,
                "Test User " + suffix,
                "test-user-" + suffix,
                "test-user-" + suffix + "@foodflow.test",
                "encoded-password",
                UserRole.WAITER
        ));
    }

    private TableJpaEntity saveTable() {
        return tableRepository.save(new TableJpaEntity(
                TABLE_NUMBER_SEQUENCE.incrementAndGet(),
                TableStatus.AVAILABLE
        ));
    }

    private MenuItemJpaEntity saveMenuItem() {
        String suffix = UUID.randomUUID().toString();
        return menuItemRepository.save(new MenuItemJpaEntity(
                null,
                "Menu Item " + suffix,
                "Test menu item",
                25.0,
                10
        ));
    }

    private AddOnJpaEntity saveAddOn() {
        String suffix = UUID.randomUUID().toString();
        return addOnRepository.save(new AddOnJpaEntity(
                null,
                "Add On " + suffix,
                5.0
        ));
    }

    private OrderJpaEntity saveOrder(UserJpaEntity user, TableJpaEntity table) {
        return orderRepository.save(new OrderJpaEntity(
                null,
                table,
                user,
                new ArrayList<>(),
                LocalDateTime.now(),
                true
        ));
    }

    private OrderItemJpaEntity createOrderItem(
            OrderJpaEntity order,
            MenuItemJpaEntity menuItem,
            UserJpaEntity testUser,
            OrderItemStatus status,
            List<AddOnJpaEntity> additions
    ) {
        return new OrderItemJpaEntity(
                null,
                order,
                menuItem,
                testUser,
                additions,
                "Test observation",
                status,
                25.0 + additions.stream().mapToDouble(AddOnJpaEntity::getPrice).sum(),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    private OrderItemJpaEntity saveOrderItem(OrderItemStatus status) {
        UserJpaEntity testUser = saveUser();
        TableJpaEntity table = saveTable();
        OrderJpaEntity order = saveOrder(testUser, table);
        MenuItemJpaEntity menuItem = saveMenuItem();
        return sut.saveAndFlush(createOrderItem(order, menuItem, testUser, status, List.of()));
    }

    @Nested
    @Tag("Functional")
    @DisplayName("Functional tests")
    class FunctionalTests {

        @Test
        @DisplayName("Should find order items by status")
        void shouldFindOrderItemsByStatus() {
            OrderItemJpaEntity pendingItem = saveOrderItem(OrderItemStatus.PENDING);
            OrderItemJpaEntity preparationItem = saveOrderItem(OrderItemStatus.PREPARATION);

            var pendingItemIds = sut.findByStatus(OrderItemStatus.PENDING)
                    .stream()
                    .map(OrderItemJpaEntity::getId)
                    .toList();

            assertThat(pendingItemIds)
                    .contains(pendingItem.getId())
                    .doesNotContain(preparationItem.getId());
        }

        @Test
        @DisplayName("Should persist order item additions")
        void shouldPersistOrderItemAdditions() {
            UserJpaEntity testUser = saveUser();
            TableJpaEntity table = saveTable();
            OrderJpaEntity order = saveOrder(testUser, table);
            MenuItemJpaEntity menuItem = saveMenuItem();
            AddOnJpaEntity firstAddOn = saveAddOn();
            AddOnJpaEntity secondAddOn = saveAddOn();
            OrderItemJpaEntity orderItem = sut.saveAndFlush(createOrderItem(
                    order,
                    menuItem,
                    testUser,
                    OrderItemStatus.PENDING,
                    List.of(firstAddOn, secondAddOn)
            ));

            entityManager.clear();

            var result = sut.findById(orderItem.getId());

            assertThat(result).isPresent();
            assertThat(result.get().getAdditions())
                    .extracting(AddOnJpaEntity::getId)
                    .containsExactlyInAnyOrder(firstAddOn.getId(), secondAddOn.getId());
        }

        @Test
        @DisplayName("Should reject an order item add-on linked to an unknown order item")
        void shouldRejectOrderItemAddOnWithUnknownOrderItem() {
            AddOnJpaEntity addOn = saveAddOn();

            assertThatThrownBy(() -> jdbcTemplate.update(
                    "INSERT INTO order_item_addons (order_item_id, add_on_id) VALUES (?, ?)",
                    UUID.randomUUID(),
                    addOn.getId()
            )).isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        @DisplayName("Should reject an order item add-on linked to an unknown add-on")
        void shouldRejectOrderItemAddOnWithUnknownAddOn() {
            OrderItemJpaEntity orderItem = saveOrderItem(OrderItemStatus.PENDING);

            assertThatThrownBy(() -> jdbcTemplate.update(
                    "INSERT INTO order_item_addons (order_item_id, add_on_id) VALUES (?, ?)",
                    orderItem.getId(),
                    UUID.randomUUID()
            )).isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        @DisplayName("Should reject an order item linked to an unknown order")
        void shouldRejectOrderItemWithUnknownOrder() {
            UserJpaEntity testUser = saveUser();
            MenuItemJpaEntity menuItem = saveMenuItem();
            OrderJpaEntity unknownOrder = entityManager.getReference(OrderJpaEntity.class, UUID.randomUUID());
            OrderItemJpaEntity orderItem = createOrderItem(
                    unknownOrder,
                    menuItem,
                    testUser,
                    OrderItemStatus.PENDING,
                    List.of()
            );

            assertThatThrownBy(() -> sut.saveAndFlush(orderItem))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        @DisplayName("Should reject an order item linked to an unknown menu item")
        void shouldRejectOrderItemWithUnknownMenuItem() {
            UserJpaEntity testUser = saveUser();
            TableJpaEntity table = saveTable();
            OrderJpaEntity order = saveOrder(testUser, table);
            MenuItemJpaEntity unknownMenuItem = entityManager.getReference(MenuItemJpaEntity.class, UUID.randomUUID());
            OrderItemJpaEntity orderItem = createOrderItem(
                    order,
                    unknownMenuItem,
                    testUser,
                    OrderItemStatus.PENDING,
                    List.of()
            );

            assertThatThrownBy(() -> sut.saveAndFlush(orderItem))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        @DisplayName("Should reject an order item linked to an unknown user")
        void shouldRejectOrderItemWithUnknownUser() {
            UserJpaEntity testUser = saveUser();
            TableJpaEntity table = saveTable();
            OrderJpaEntity order = saveOrder(testUser, table);
            MenuItemJpaEntity menuItem = saveMenuItem();
            UserJpaEntity unknownUser = entityManager.getReference(UserJpaEntity.class, UUID.randomUUID());
            OrderItemJpaEntity orderItem = createOrderItem(
                    order,
                    menuItem,
                    unknownUser,
                    OrderItemStatus.PENDING,
                    List.of()
            );

            assertThatThrownBy(() -> sut.saveAndFlush(orderItem))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }
    }

    @Nested
    @Tag("Structural")
    @DisplayName("Structural tests")
    class StructuralTests {

        @ParameterizedTest(name = "savedStatus={0}, queriedStatus={1}, shouldFind={2}")
        @CsvSource({
                "PENDING, PENDING, true",
                "PENDING, PREPARATION, false",
                "PREPARATION, PREPARATION, true",
                "PREPARATION, FINISHED, false",
                "FINISHED, FINISHED, true"
        })
        @DisplayName("Should match only the exact order item status")
        void shouldMatchOnlyExactOrderItemStatus(
                OrderItemStatus savedStatus,
                OrderItemStatus queriedStatus,
                boolean shouldFind
        ) {
            OrderItemJpaEntity orderItem = saveOrderItem(savedStatus);

            var resultIds = sut.findByStatus(queriedStatus)
                    .stream()
                    .map(OrderItemJpaEntity::getId)
                    .toList();

            if (shouldFind) {
                assertThat(resultIds).contains(orderItem.getId());
            } else {
                assertThat(resultIds).doesNotContain(orderItem.getId());
            }
        }
    }
}
