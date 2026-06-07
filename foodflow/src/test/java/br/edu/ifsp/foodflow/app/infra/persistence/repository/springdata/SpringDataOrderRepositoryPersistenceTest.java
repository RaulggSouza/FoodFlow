package br.edu.ifsp.foodflow.app.infra.persistence.repository.springdata;

import br.edu.ifsp.foodflow.app.domain.table.TableStatus;
import br.edu.ifsp.foodflow.app.domain.user.UserRole;
import br.edu.ifsp.foodflow.app.infra.persistence.entity.OrderJpaEntity;
import br.edu.ifsp.foodflow.app.infra.persistence.entity.TableJpaEntity;
import br.edu.ifsp.foodflow.app.infra.persistence.entity.UserJpaEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


@SpringBootTest
@Transactional
@Tag("PersistenceTest")
@Tag("IntegrationTest")
class SpringDataOrderRepositoryPersistenceTest {

    private static final AtomicInteger TABLE_NUMBER_SEQUENCE = new AtomicInteger(10_000);

    @Autowired
    private SpringDataOrderRepository sut;

    @Autowired
    private SpringDataTableRepository tableRepository;

    @Autowired
    private SpringDataUserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    private UserJpaEntity testUser;

    @BeforeEach
    void setUp() {
        testUser = userRepository.save(createUser());
    }

    private UserJpaEntity createUser() {
        String suffix = UUID.randomUUID().toString();
        return new UserJpaEntity(
                null,
                "Test User " + suffix,
                "test-user-" + suffix,
                "test-user-" + suffix + "@foodflow.test",
                "encoded-password",
                UserRole.WAITER
        );
    }

    private TableJpaEntity saveTable() {
        return tableRepository.save(new TableJpaEntity(
                TABLE_NUMBER_SEQUENCE.incrementAndGet(),
                TableStatus.AVAILABLE
        ));
    }

    private OrderJpaEntity saveOrder(TableJpaEntity table, boolean active) {
        return sut.saveAndFlush(new OrderJpaEntity(
                null,
                table,
                testUser,
                new ArrayList<>(),
                LocalDateTime.now(),
                active
        ));
    }

    @Nested
    @Tag("Functional")
    @DisplayName("Functional tests")
    class FunctionalTests {

        @Test
        @DisplayName("Should find the active order for the given table")
        void shouldFindActiveOrderByTable() {
            TableJpaEntity table = saveTable();
            OrderJpaEntity activeOrder = saveOrder(table, true);

            var result = sut.findByTableAndActiveTrue(table);

            assertThat(result).isPresent();
            assertThat(result.get().getId()).isEqualTo(activeOrder.getId());
        }

        @Test
        @DisplayName("Should return empty when the table has no order")
        void shouldReturnEmptyWhenTableHasNoOrder() {
            TableJpaEntity table = saveTable();

            var result = sut.findByTableAndActiveTrue(table);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should list only active orders created by the fixture")
        void shouldListOnlyActiveOrdersCreatedInFixture() {
            OrderJpaEntity activeOrder = saveOrder(saveTable(), true);
            OrderJpaEntity inactiveOrder = saveOrder(saveTable(), false);

            var activeOrderIds = sut.findByActiveTrue()
                    .stream()
                    .map(OrderJpaEntity::getId)
                    .toList();

            assertThat(activeOrderIds)
                    .contains(activeOrder.getId())
                    .doesNotContain(inactiveOrder.getId());
        }

        @Test
        @DisplayName("Should reject an order linked to an unknown user")
        void shouldRejectOrderWithUnknownUser() {
            TableJpaEntity table = saveTable();
            UserJpaEntity unknownUser = entityManager.getReference(UserJpaEntity.class, UUID.randomUUID());
            OrderJpaEntity order = new OrderJpaEntity(
                    null,
                    table,
                    unknownUser,
                    new ArrayList<>(),
                    LocalDateTime.now(),
                    true
            );

            assertThatThrownBy(() -> sut.saveAndFlush(order))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        @DisplayName("Should reject an order linked to an unknown table")
        void shouldRejectOrderWithUnknownTable() {
            TableJpaEntity unknownTable = entityManager.getReference(
                    TableJpaEntity.class,
                    TABLE_NUMBER_SEQUENCE.incrementAndGet()
            );
            OrderJpaEntity order = new OrderJpaEntity(
                    null,
                    unknownTable,
                    testUser,
                    new ArrayList<>(),
                    LocalDateTime.now(),
                    true
            );

            assertThatThrownBy(() -> sut.saveAndFlush(order))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }
    }

    @Nested
    @Tag("Structural")
    @DisplayName("Structural tests")
    class StructuralTests {

        @ParameterizedTest(name = "sameTable={0}, active={1}, shouldFind={2}")
        @CsvSource({
                "true, true, true",
                "true, false, false",
                "false, true, false",
                "false, false, false"
        })
        @DisplayName("Should satisfy the matching table AND active order decision")
        void shouldRespectTableAndActiveDecision(boolean sameTable, boolean active, boolean shouldFind) {
            TableJpaEntity requestedTable = saveTable();
            TableJpaEntity persistedOrderTable = sameTable ? requestedTable : saveTable();
            OrderJpaEntity persistedOrder = saveOrder(persistedOrderTable, active);

            var result = sut.findByTableAndActiveTrue(requestedTable);

            if (shouldFind) {
                assertThat(result).isPresent();
                assertThat(result.get().getId()).isEqualTo(persistedOrder.getId());
            } else {
                assertThat(result).isEmpty();
            }
        }
    }

}
