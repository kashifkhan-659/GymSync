package com.gymsync.bl.domain;

/**
 * A food with nutrients per serving (BR-12). Creator of NutritionInfo; Information Expert for the
 * nutrition of a portion. UC-04.
 */
public class Food {

    private final int foodId;
    private String name;
    private String servingSize;
    private double calories;
    private double protein;
    private double carbs;
    private double fat;

    public Food(String name, String servingSize, double calories, double protein, double carbs, double fat) {
        this.foodId = Ids.next("foods");
        this.name = name;
        this.servingSize = servingSize;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
    }

    // addition (§11.4): restore constructor, used only by stores
    public Food(int foodId, String name, String servingSize, double calories, double protein, double carbs,
                double fat) {
        this.foodId = foodId;
        this.name = name;
        this.servingSize = servingSize;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
    }

    public String getDetails() {
        return String.format("%s (%s): %.0f kcal, protein %.1f g, carbs %.1f g, fat %.1f g",
                name, servingSize, calories, protein, carbs, fat);
    }

    /** portionSize = number of servings. */
    public NutritionInfo getNutritionFor(double portionSize) {
        return new NutritionInfo(calories * portionSize, protein * portionSize, carbs * portionSize, fat * portionSize);
    }

    // addition (§11.4): getters for display and persistence
    public int getFoodId() {
        return foodId;
    }

    public String getName() {
        return name;
    }

    public String getServingSize() {
        return servingSize;
    }

    public double getCalories() {
        return calories;
    }

    public double getProtein() {
        return protein;
    }

    public double getCarbs() {
        return carbs;
    }

    public double getFat() {
        return fat;//Oye moteeeeee
    }
}
