package br.edu.ifsp.foodflow.app.domain.menuItem;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class MenuItem {
    private UUID id;
    private String name;
    private String description;
    private Double price;
    private Integer availableQuantity;

    public MenuItem(String name, String description, Double price, Integer availableQuantity) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.availableQuantity = availableQuantity;
    }
}
