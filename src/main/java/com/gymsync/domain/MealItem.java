package com.gymsync.domain;

/**
 * A food and its portion inside a meal. UC-04.
 */
public class MealItem {

    private double portionSize;
    private final Food food;
    private final MealLog mealLog;

    MealItem(MealLog mealLog, Food food, double portionSize) {
        this.mealLog = mealLog;
        this.food = food;
        this.portionSize = portionSize;
    }

    public NutritionInfo getNutrition() {
        return food.getNutritionFor(portionSize);
    }

    // addition (§11.4): getters for display and persistence
    public Food getFood() {
        return food;
    }

    public double getPortionSize() {
        return portionSize;
    }
}
