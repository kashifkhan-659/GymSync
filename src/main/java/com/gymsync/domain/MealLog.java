package com.gymsync.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * One meal. Creator of MealItem; Information Expert for the meal's nutrition totals. UC-04, UC-05.
 */
public class MealLog {

    public static final String BREAKFAST = "BREAKFAST";
    public static final String LUNCH = "LUNCH";
    public static final String DINNER = "DINNER";
    public static final String SNACK = "SNACK";

    public static final String DRAFT = "DRAFT";
    public static final String COMPLETE = "COMPLETE";

    private final int mealId;
    private LocalDate date;
    private String mealType;
    private String status = DRAFT;
    private final List<MealItem> items = new ArrayList<>();

    MealLog(LocalDate date, String mealType) {
        this.mealId = Ids.next("meal_logs");
        this.date = date;
        this.mealType = mealType;
    }

    /** BR-12: portion = number of servings, above 0. */
    public MealItem addItem(Food food, double portionSize) {
        if (portionSize <= 0) {
            throw new IllegalArgumentException("Portion must be above 0.");
        }
        MealItem item = new MealItem(this, food, portionSize);
        items.add(item);
        return item;
    }

    public NutritionInfo calculateTotals() {
        return items.stream().map(MealItem::getNutrition).reduce(new NutritionInfo(0, 0, 0, 0), NutritionInfo::add);
    }

    public void complete() {
        if (items.isEmpty()) {
            throw new IllegalStateException("Add at least one food before confirming the meal.");
        }
        status = COMPLETE;
    }

    // addition (§11.4): getters for display and persistence
    public int getMealId() {
        return mealId;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getMealType() {
        return mealType;
    }

    public String getStatus() {
        return status;
    }

    public boolean isComplete() {
        return COMPLETE.equals(status);
    }

    public List<MealItem> getItems() {
        return List.copyOf(items);
    }
}
