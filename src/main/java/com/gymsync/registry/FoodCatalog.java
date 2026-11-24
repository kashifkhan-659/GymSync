package com.gymsync.registry;

import com.gymsync.domain.Food;
import com.gymsync.persistence.FoodStore;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure Fabrication: all foods. UC-04.
 */
public class FoodCatalog {

    private final List<Food> foods = new ArrayList<>();
    private final FoodStore store;

    // addition (§11.3)
    public FoodCatalog(FoodStore store) {
        this.store = store;
    }

    // addition (§11.3)
    public void load() {
        foods.clear();
        foods.addAll(store.loadAll());
    }

    // addition (§11.3)
    public void save() {
        store.saveAll(foods);
    }

    /** Case-insensitive part of the name. A blank keyword lists every food. */
    public List<Food> searchFood(String keyword) {
        String k = keyword.trim().toLowerCase();
        return foods.stream().filter(f -> f.getName().toLowerCase().contains(k)).toList();
    }

    public Food findFood(int foodId) {
        return foods.stream().filter(f -> f.getFoodId() == foodId).findFirst().orElse(null);
    }

    public void addFood(Food food) {
        foods.add(food);
    }
}
