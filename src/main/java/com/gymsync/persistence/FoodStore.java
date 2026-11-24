package com.gymsync.persistence;

import com.gymsync.domain.Food;
import com.gymsync.domain.Ids;

import java.util.ArrayList;
import java.util.List;

/**
 * addition (§11.1): reads and snapshot-saves table foods for FoodCatalog.
 */
public class FoodStore {

    private final Database db;

    public FoodStore(Database db) {
        this.db = db;
    }

    public List<Food> loadAll() {
        List<Food> foods = new ArrayList<>();
        db.transaction(c -> Database.forEach(c, "SELECT * FROM foods ORDER BY id", rs -> {
            foods.add(new Food(rs.getInt("id"), rs.getString("name"), rs.getString("serving_size"),
                    rs.getDouble("calories"), rs.getDouble("protein"), rs.getDouble("carbs"), rs.getDouble("fat")));
            Ids.seed("foods", rs.getInt("id"));
        }));
        return foods;
    }

    public void saveAll(List<Food> foods) {
        db.transaction(c -> {
            Database.clear(c, "foods");
            for (Food f : foods) {
                Database.insert(c, "foods", f.getFoodId(), f.getName(), f.getServingSize(),
                        f.getCalories(), f.getProtein(), f.getCarbs(), f.getFat());
            }
        });
    }
}
