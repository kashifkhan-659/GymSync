package com.gymsync.bl.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** BR-12: Food.getNutritionFor, NutritionInfo.add, MealLog.calculateTotals. */
class NutritionTest {

    private final Food roti = new Food("Roti", "1 piece", 120, 3, 25, 1);
    private final Food lassi = new Food("Lassi", "1 glass", 200, 8, 30, 6);

    private static void assertNutrition(NutritionInfo n, double kcal, double protein, double carbs, double fat) {
        assertEquals(kcal, n.getCalories(), 0.001);
        assertEquals(protein, n.getProtein(), 0.001);
        assertEquals(carbs, n.getCarbs(), 0.001);
        assertEquals(fat, n.getFat(), 0.001);
    }

    @Test
    void nutritionScalesWithServings() {
        assertNutrition(roti.getNutritionFor(1.5), 180, 4.5, 37.5, 1.5);
    }

    @Test
    void addSumsEachValue() {
        assertNutrition(roti.getNutritionFor(1).add(lassi.getNutritionFor(1)), 320, 11, 55, 7);
    }

    @Test
    void mealTotalsSumItems() {
        MealLog meal = new MealLog(LocalDate.now(), MealLog.LUNCH);
        meal.addItem(roti, 2);
        meal.addItem(lassi, 1);
        assertNutrition(meal.calculateTotals(), 440, 14, 80, 8);
        assertThrows(IllegalArgumentException.class, () -> meal.addItem(roti, 0));
    }
}
