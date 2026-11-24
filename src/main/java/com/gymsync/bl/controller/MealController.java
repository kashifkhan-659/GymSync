package com.gymsync.bl.controller;

import com.gymsync.bl.domain.Food;
import com.gymsync.bl.domain.MealLog;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.NutritionInfo;
import com.gymsync.bl.registry.FoodCatalog;
import com.gymsync.bl.registry.UserRegistry;

import java.time.LocalDate;
import java.util.List;

/**
 * GRASP Controller for UC-04 Log Meals (SD uc04).
 */
public class MealController {

    public static final List<String> MEAL_TYPES = List.of(MealLog.BREAKFAST, MealLog.LUNCH, MealLog.DINNER, MealLog.SNACK);

    private final Member member;
    private MealLog mealLog;
    private Food selectedFood;
    private String details;
    private double calorieTarget;
    private boolean overTarget;

    private final FoodCatalog foodCatalog;
    private final UserRegistry users;

    // addition (§11.8b): UserRegistry is needed only for save() (architecture §9)
    public MealController(Member member, FoodCatalog foodCatalog, UserRegistry users) {
        this.member = member;
        this.foodCatalog = foodCatalog;
        this.users = users;
    }

    // SD UC-04 steps 1-2: the screen shows the date and the meal types
    public void selectLogMeal() {
        mealLog = null;
    }

    // SD UC-04 steps 3-4: returns the recent foods
    public List<Food> selectMealType(String mealType) {
        mealLog = member.createMealLog(LocalDate.now(), mealType);
        return member.getRecentFoods();
    }

    // SD UC-04 steps 5-6
    public List<Food> searchFood(String keyword) {
        return foodCatalog.searchFood(keyword);
    }

    // SD UC-04 steps 7-8
    public Food selectFood(int foodId) {
        Food f = foodCatalog.findFood(foodId);
        if (f == null) {
            throw new GymSyncException("That food is not in the catalog. Search again or add it as a new food.");
        }
        details = f.getDetails();
        selectedFood = f;
        return f;
    }

    // SD UC-04 steps 9-10
    public NutritionInfo addFood(int foodId, double portionSize) {
        if (mealLog == null) {
            throw new GymSyncException("Choose a meal type first.");
        }
        if (selectedFood == null || selectedFood.getFoodId() != foodId) {
            throw new GymSyncException("Select the food first.");
        }
        try {
            mealLog.addItem(selectedFood, portionSize);
        } catch (IllegalArgumentException e) { // 9a (not drawn)
            throw new GymSyncException(e.getMessage() + " Enter the number of servings, for example 1.5.");
        }
        return mealLog.calculateTotals();
    }

    // SD UC-04 steps 11-12
    public NutritionInfo confirmMeal() {
        if (mealLog == null) {
            throw new GymSyncException("Choose a meal type first.");
        }
        try {
            mealLog.complete();
        } catch (IllegalStateException e) {
            throw new GymSyncException(e.getMessage());
        }
        NutritionInfo dayTotals = member.getDailyTotals(LocalDate.now());
        calorieTarget = member.getCalorieTarget();
        overTarget = dayTotals.getCalories() > calorieTarget; // opt 12a: notice, the meal is still saved
        users.save(); // architecture §9
        return dayTotals;
    }

    // addition (§11.8): UC-04 6a, a new food with approximate values
    public Food addNewFood(String name, String servingSize, double calories, double protein, double carbs, double fat) {
        if (name == null || name.isBlank() || calories < 0 || protein < 0 || carbs < 0 || fat < 0) {
            throw new GymSyncException("Give the food a name, and use 0 or more for each nutrient.");
        }
        Food food = new Food(name.trim(), servingSize, calories, protein, carbs, fat);
        foodCatalog.addFood(food);
        foodCatalog.save();
        return food;
    }

    // ---- addition (§11.8): multi-value returns (rule §5.3) ----

    public String getDetails() {
        return details;
    }

    public double getCalorieTarget() {
        return calorieTarget;
    }

    public boolean isOverTarget() {
        return overTarget;
    }
}
