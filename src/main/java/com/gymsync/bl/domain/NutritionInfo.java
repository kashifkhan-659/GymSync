package com.gymsync.bl.domain;

/**
 * Immutable calories and macros. Created by Food; add() returns a new object. UC-04.
 */
public class NutritionInfo {

    private final double calories;
    private final double protein;
    private final double carbs;
    private final double fat;

    NutritionInfo(double calories, double protein, double carbs, double fat) {
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
    }

    public NutritionInfo add(NutritionInfo other) {
        return new NutritionInfo(calories + other.calories, protein + other.protein,
                carbs + other.carbs, fat + other.fat);
    }

    public double getCalories() {
        return calories;
    }

    // addition (§11.4): getters for display
    public double getProtein() {
        return protein;
    }

    public double getCarbs() {
        return carbs;
    }

    public double getFat() {
        return fat;
    }
}
