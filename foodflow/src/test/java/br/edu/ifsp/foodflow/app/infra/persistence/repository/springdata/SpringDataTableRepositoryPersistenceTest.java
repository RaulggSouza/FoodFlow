package br.edu.ifsp.foodflow.app.infra.persistence.repository.springdata;

import br.edu.ifsp.foodflow.app.domain.table.TableStatus;
import br.edu.ifsp.foodflow.app.infra.persistence.entity.TableJpaEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@Tag("PersistenceTest")
@Tag("IntegrationTest")
class SpringDataTableRepositoryPersistenceTest {

    private static final AtomicInteger TABLE_NUMBER_SEQUENCE = new AtomicInteger(30_000);

    @Autowired
    private SpringDataTableRepository sut;

    @Autowired
    private EntityManager entityManager;

    private TableJpaEntity saveTable(TableStatus status) {
        return sut.saveAndFlush(new TableJpaEntity(
                TABLE_NUMBER_SEQUENCE.incrementAndGet(),
                status
        ));
    }

    @Nested
    @Tag("Functional")
    @DisplayName("Functional tests")
    class FunctionalTests {

        @Test
        @DisplayName("Should find a table by number")
        void shouldFindTableByNumber() {
            TableJpaEntity table = saveTable(TableStatus.AVAILABLE);

            var result = sut.findById(table.getTableNumber());

            assertThat(result).isPresent();
            assertThat(result.get().getTableNumber()).isEqualTo(table.getTableNumber());
            assertThat(result.get().getStatus()).isEqualTo(TableStatus.AVAILABLE);
        }

        @Test
        @DisplayName("Should return empty for an unknown table number")
        void shouldReturnEmptyForUnknownTableNumber() {
            TableJpaEntity table = saveTable(TableStatus.AVAILABLE);

            var result = sut.findById(table.getTableNumber() + 1);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should persist table status update")
        void shouldPersistTableStatusUpdate() {
            TableJpaEntity table = saveTable(TableStatus.AVAILABLE);
            table.setStatus(TableStatus.OCCUPIED);

            sut.saveAndFlush(table);
            entityManager.clear();

            var result = sut.findById(table.getTableNumber());

            assertThat(result).isPresent();
            assertThat(result.get().getStatus()).isEqualTo(TableStatus.OCCUPIED);
        }
    }
}
