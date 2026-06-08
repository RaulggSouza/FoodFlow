package br.edu.ifsp.foodflow.app.utils;

import br.edu.ifsp.foodflow.app.domain.table.Table;
import br.edu.ifsp.foodflow.app.domain.user.User;
import br.edu.ifsp.foodflow.app.domain.user.UserRole;
import com.github.javafaker.Faker;

public class EntityBuilder {
    private static final Faker faker = Faker.instance();

    public static User createRandomUser(String password, UserRole role) {
        return new User(
                faker.name().fullName(),
                faker.name().username(),
                faker.internet().emailAddress(),
                password,
                role
        );
    }

    public static Table createRandomTable() {
        return new Table(faker.number().numberBetween(100, 1000));
    }
}
