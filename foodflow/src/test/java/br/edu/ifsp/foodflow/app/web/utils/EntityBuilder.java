package br.edu.ifsp.foodflow.app.web.utils;

import br.edu.ifsp.foodflow.app.domain.addOn.AddOn;
import br.edu.ifsp.foodflow.app.domain.menuItem.MenuItem;
import br.edu.ifsp.foodflow.app.domain.order.Order;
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

    public static Order createRandomOrder(Table table, User responsibleUser) {
        return new Order(table, responsibleUser);
    }

    public static MenuItem createRandomMenuItem(double price) {
        return new MenuItem(
                faker.food().ingredient(),
                faker.lorem().sentence(),
                price,
                faker.number().numberBetween(1, 10)
        );
    }

    public static AddOn createRandomAddOn(double price) {
        return new AddOn(
                faker.food().spice(),
                price
        );
    }
}
