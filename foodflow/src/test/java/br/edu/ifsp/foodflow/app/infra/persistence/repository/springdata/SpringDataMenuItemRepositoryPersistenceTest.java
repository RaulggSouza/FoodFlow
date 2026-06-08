package br.edu.ifsp.foodflow.app.infra.persistence.repository.springdata;

import br.edu.ifsp.foodflow.app.infra.persistence.entity.MenuItemJpaEntity;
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
class SpringDataMenuItemRepositoryPersistenceTest {

    @Autowired
    private SpringDataMenuItemRepository sut;

    @Autowired
    private EntityManager entityManager;

    private MenuItemJpaEntity createMenuItem() {
        String suffix = UUID.randomUUID().toString();
        return new MenuItemJpaEntity(
                null,
                "Menu Item " + suffix,
                "Test menu item",
                35.0,
                10
        );
    }

    private MenuItemJpaEntity saveMenuItem() {
        return sut.saveAndFlush(createMenuItem());
    }

    @Nested
    @Tag("Functional")
    @DisplayName("Functional tests")
    class FunctionalTests {

        @Test
        @DisplayName("Should persist menu item fields")
        void shouldPersistMenuItemFields() {
            MenuItemJpaEntity menuItem = saveMenuItem();

            entityManager.clear();

            var result = sut.findById(menuItem.getId());

            assertThat(result).isPresent();
            assertThat(result.get().getName()).isEqualTo(menuItem.getName());
            assertThat(result.get().getDescription()).isEqualTo(menuItem.getDescription());
            assertThat(result.get().getPrice()).isEqualTo(menuItem.getPrice());
            assertThat(result.get().getAvailableQuantity()).isEqualTo(menuItem.getAvailableQuantity());
        }

        @Test
        @DisplayName("Should return empty for an unknown menu item")
        void shouldReturnEmptyForUnknownMenuItem() {
            saveMenuItem();

            var result = sut.findById(UUID.randomUUID());

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should persist menu item quantity update")
        void shouldPersistMenuItemQuantityUpdate() {
            MenuItemJpaEntity menuItem = saveMenuItem();
            menuItem.setAvailableQuantity(0);

            sut.saveAndFlush(menuItem);
            entityManager.clear();

            var result = sut.findById(menuItem.getId());

            assertThat(result).isPresent();
            assertThat(result.get().getAvailableQuantity()).isZero();
        }
    }
}
