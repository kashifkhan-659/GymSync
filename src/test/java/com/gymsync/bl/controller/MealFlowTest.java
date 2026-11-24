package com.gymsync.bl.controller;

import com.gymsync.app.AppContext;
import com.gymsync.bl.domain.Food;
import com.gymsync.bl.domain.MealLog;
import com.gymsync.bl.domain.NutritionInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** UC-04 main scenario, 6a, 9a and 12a, in SSD order. */
class MealFlowTest {

    @TempDir
    Path dir;

    private String db;
    private AppContext ctx;

    @BeforeEach
    void setUp() {
        db = dir.resolve("uc04.db").toString();
        ctx = new AppContext(db);
        ctx.newSessionController().login("ahmed@gymsync.pk", "member123");
    }

    @Test
    void logMealUnderThenOverTheDailyTarget12a() {
        MealController c = ctx.newMealController();
        c.selectLogMeal();
        assertFalse(c.selectMealType(MealLog.LUNCH).isEmpty()); // recent foods
        Food biryani = c.searchFood("biryani").get(0);
        c.selectFood(biryani.getFoodId());
        assertTrue(c.getDetails().startsWith("Chicken Biryani"));
        NutritionInfo meal = c.addFood(biryani.getFoodId(), 2);
        assertEquals(1000, meal.getCalories(), 0.001);
        assertEquals(1000, c.confirmMeal().getCalories(), 0.001); // first meal logged today
        assertEquals(2200, c.getCalorieTarget()); // Ahmed's plan target
        assertFalse(c.isOverTarget());

        MealController dinner = ctx.newMealController();
        dinner.selectMealType(MealLog.DINNER);
        dinner.selectFood(biryani.getFoodId());
        dinner.addFood(biryani.getFoodId(), 3);
        assertEquals(2500, dinner.confirmMeal().getCalories(), 0.001);
        assertTrue(dinner.isOverTarget()); // notice, but still saved

        long savedToday = new AppContext(db).getUsers().findMember("ahmed@gymsync.pk").getMealLogs().stream()
                .filter(m -> m.getDate().equals(LocalDate.now())).count();
        assertEquals(2, savedToday);
    }

    @Test
    void zeroPortionIsRejected9a() {
        MealController c = ctx.newMealController();
        c.selectMealType(MealLog.SNACK);
        Food chai = c.searchFood("chai").get(0);
        c.selectFood(chai.getFoodId());
        assertThrows(GymSyncException.class, () -> c.addFood(chai.getFoodId(), 0));
        assertThrows(GymSyncException.class, c::confirmMeal); // no items yet
    }

    @Test
    void unknownFoodCanBeAdded6a() {
        MealController c = ctx.newMealController();
        c.selectMealType(MealLog.BREAKFAST);
        assertTrue(c.searchFood("halwa puri").isEmpty());
        Food halwa = c.addNewFood("Halwa Puri", "1 plate", 650, 12, 80, 30);
        c.selectFood(halwa.getFoodId());
        c.addFood(halwa.getFoodId(), 1);
        c.confirmMeal();
        assertEquals(1, new AppContext(db).getFoodCatalog().searchFood("halwa").size());
    }
}
