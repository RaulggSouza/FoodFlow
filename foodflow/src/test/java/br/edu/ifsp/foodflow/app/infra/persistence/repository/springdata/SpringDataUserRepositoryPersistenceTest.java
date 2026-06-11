package br.edu.ifsp.foodflow.app.infra.persistence.repository.springdata;

import br.edu.ifsp.foodflow.app.domain.user.UserRole;
import br.edu.ifsp.foodflow.app.infra.persistence.entity.UserJpaEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
@Tag("PersistenceTest")
@Tag("IntegrationTest")
class SpringDataUserRepositoryPersistenceTest {

    @Autowired
    private SpringDataUserRepository sut;

    private UserJpaEntity createUser() {
        String suffix = UUID.randomUUID().toString();
        return createUser("test-user-" + suffix, "test-user-" + suffix + "@foodflow.test");
    }

    private UserJpaEntity createUser(String username, String email) {
        return new UserJpaEntity(
                null,
                "Test User",
                username,
                email,
                "encoded-password",
                UserRole.WAITER
        );
    }

    private UserJpaEntity saveUser() {
        return sut.saveAndFlush(createUser());
    }

    @Nested
    @Tag("Functional")
    @DisplayName("Functional tests")
    class FunctionalTests {

        @Test
        @DisplayName("Should find a user by username")
        void shouldFindUserByUsername() {
            UserJpaEntity user = saveUser();

            var result = sut.findByUsername(user.getUsername());

            assertThat(result).isPresent();
            assertThat(result.get().getId()).isEqualTo(user.getId());
            assertThat(result.get().getUsername()).isEqualTo(user.getUsername());
        }

        @Test
        @DisplayName("Should return empty for an unknown username")
        void shouldReturnEmptyForUnknownUsername() {
            saveUser();

            var result = sut.findByUsername("unknown-" + UUID.randomUUID());

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should reject users with duplicate username")
        void shouldRejectDuplicateUsername() {
            UserJpaEntity user = saveUser();
            UserJpaEntity duplicateUsername = createUser(user.getUsername(), "duplicate-" + UUID.randomUUID() + "@foodflow.test");

            assertThatThrownBy(() -> sut.saveAndFlush(duplicateUsername))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        @DisplayName("Should reject users with duplicate email")
        void shouldRejectDuplicateEmail() {
            UserJpaEntity user = saveUser();
            UserJpaEntity duplicateEmail = createUser("duplicate-" + UUID.randomUUID(), user.getEmail());

            assertThatThrownBy(() -> sut.saveAndFlush(duplicateEmail))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }
    }

    @Nested
    @Tag("Structural")
    @DisplayName("Structural tests")
    class StructuralTests {

        @ParameterizedTest(name = "variant={0}, shouldFind={1}")
        @CsvSource({
                "exact, true",
                "uppercase, false",
                "prefix, false",
                "suffix, false"
        })
        @DisplayName("Should match only the exact username value")
        void shouldMatchOnlyExactUsernameValue(String variant, boolean shouldFind) {
            UserJpaEntity user = saveUser();
            String queryUsername = switch (variant) {
                case "exact" -> user.getUsername();
                case "uppercase" -> user.getUsername().toUpperCase();
                case "prefix" -> user.getUsername().substring(0, user.getUsername().length() - 1);
                case "suffix" -> user.getUsername() + "-extra";
                default -> throw new IllegalArgumentException("Unknown username variant: " + variant);
            };

            var result = sut.findByUsername(queryUsername);

            if (shouldFind) {
                assertThat(result).isPresent();
                assertThat(result.get().getId()).isEqualTo(user.getId());
            } else {
                assertThat(result).isEmpty();
            }
        }
    }
}
