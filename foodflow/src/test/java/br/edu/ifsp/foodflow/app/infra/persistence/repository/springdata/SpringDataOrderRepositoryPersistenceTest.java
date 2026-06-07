package br.edu.ifsp.foodflow.app.infra.persistence.repository.springdata;

import br.edu.ifsp.foodflow.app.domain.table.TableStatus;
import br.edu.ifsp.foodflow.app.domain.user.UserRole;
import br.edu.ifsp.foodflow.app.infra.persistence.entity.OrderJpaEntity;
import br.edu.ifsp.foodflow.app.infra.persistence.entity.TableJpaEntity;
import br.edu.ifsp.foodflow.app.infra.persistence.entity.UserJpaEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;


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
}
