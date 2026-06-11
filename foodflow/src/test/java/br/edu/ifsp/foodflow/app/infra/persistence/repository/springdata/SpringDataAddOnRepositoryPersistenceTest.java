package br.edu.ifsp.foodflow.app.infra.persistence.repository.springdata;

import br.edu.ifsp.foodflow.app.infra.persistence.entity.AddOnJpaEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@Tag("PersistenceTest")
@Tag("IntegrationTest")
class SpringDataAddOnRepositoryPersistenceTest {

    @Autowired
    private SpringDataAddOnRepository sut;

    @Autowired
    private EntityManager entityManager;

    private AddOnJpaEntity createAddOn() {
        String suffix = UUID.randomUUID().toString();
        return new AddOnJpaEntity(
                null,
                "Add On " + suffix,
                5.0
        );
    }

    private AddOnJpaEntity saveAddOn() {
        return sut.saveAndFlush(createAddOn());
    }

    @Nested
    @Tag("Functional")
    @DisplayName("Functional tests")
    class FunctionalTests {

        @Test
        @DisplayName("Should persist add-on fields")
        void shouldPersistAddOnFields() {
            AddOnJpaEntity addOn = saveAddOn();

            entityManager.clear();

            var result = sut.findById(addOn.getId());

            assertThat(result).isPresent();
            assertThat(result.get().getName()).isEqualTo(addOn.getName());
            assertThat(result.get().getPrice()).isEqualTo(addOn.getPrice());
        }

        @Test
        @DisplayName("Should return empty for an unknown add-on")
        void shouldReturnEmptyForUnknownAddOn() {
            saveAddOn();

            var result = sut.findById(UUID.randomUUID());

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should persist add-on price update")
        void shouldPersistAddOnPriceUpdate() {
            AddOnJpaEntity addOn = saveAddOn();
            addOn.setPrice(0.0);

            sut.saveAndFlush(addOn);
            entityManager.clear();

            var result = sut.findById(addOn.getId());

            assertThat(result).isPresent();
            assertThat(result.get().getPrice()).isZero();
        }
    }
}
