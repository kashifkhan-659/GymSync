package com.gymsync.db;

import com.gymsync.bl.domain.Admin;
import com.gymsync.bl.domain.AttendanceRecord;
import com.gymsync.bl.domain.Exercise;
import com.gymsync.bl.domain.Feedback;
import com.gymsync.bl.domain.FitnessGoal;
import com.gymsync.bl.domain.Food;
import com.gymsync.bl.domain.GymArea;
import com.gymsync.bl.domain.Ids;
import com.gymsync.bl.domain.MealLog;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Membership;
import com.gymsync.bl.domain.MembershipPlan;
import com.gymsync.bl.domain.Payment;
import com.gymsync.bl.domain.PlanExercise;
import com.gymsync.bl.domain.ScheduleEntry;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.domain.TrainingPlan;
import com.gymsync.bl.domain.User;
import com.gymsync.bl.domain.WorkoutLog;
import com.gymsync.bl.registry.AttendanceRegistry;
import com.gymsync.bl.registry.ExerciseLibrary;
import com.gymsync.bl.registry.FoodCatalog;
import com.gymsync.bl.registry.PlanCatalog;
import com.gymsync.bl.registry.Timetable;
import com.gymsync.bl.registry.UserRegistry;
import com.gymsync.bl.service.INotificationService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

/**
 * addition (§11.1): demo data from prd.md §8, built with the normal domain methods, then saved.
 * Runs only when there are no members (first start or after deleting data/gymsync.db).
 */
public final class Seeder {

    private Seeder() {
    }

    public static void seed(PlanCatalog plans, ExerciseLibrary library, FoodCatalog foods, UserRegistry users,
                            Timetable timetable, AttendanceRegistry attendance, INotificationService notifier) {
        LocalDate today = LocalDate.now();
        LocalDate sixWeeksAgo = today.minusWeeks(6);

        // Plans (BR-3)
        MembershipPlan monthly = plans.addPlan("Monthly", 1, 4000);
        MembershipPlan quarterly = plans.addPlan("Quarterly", 3, 11000);
        plans.addPlan("Yearly", 12, 40000);

        Map<String, Exercise> ex = exercises(library);
        Map<String, Food> food = foods(foods);

        // Accounts
        Admin admin = new Admin("Admin", "admin@gymsync.pk", "03000000000", "admin123", "FULL");
        Trainer ali = new Trainer("Ali Raza", "ali.trainer@gymsync.pk", "03001111111", "trainer123",
                "Strength", Trainer.DEFAULT_MAX_MEMBERS, Trainer.ACTIVE);
        Trainer sana = new Trainer("Sana Malik", "sana.trainer@gymsync.pk", "03002222222", "trainer123",
                "Cardio", Trainer.DEFAULT_MAX_MEMBERS, Trainer.ACTIVE);
        Trainer omar = new Trainer("Omar Farooq", "omar.trainer@gymsync.pk", "03003333333", "trainer123",
                "Yoga", Trainer.DEFAULT_MAX_MEMBERS, Trainer.ON_LEAVE);
        users.addAdmin(admin);
        users.addTrainer(ali);
        users.addTrainer(sana);
        users.addTrainer(omar);
        Member ahmed = users.createMember("Ahmed Khan", "ahmed@gymsync.pk", "03004444444",
                LocalDate.of(1998, 4, 12), "member123");
        Member ayesha = users.createMember("Ayesha Siddiqui", "ayesha@gymsync.pk", "03005555555",
                LocalDate.of(2000, 9, 3), "member123");
        Member bilal = users.createMember("Bilal Ahmed", "bilal@gymsync.pk", "03006666666",
                LocalDate.of(1995, 1, 20), "member123");

        // Memberships: Ahmed ACTIVE, Ayesha FROZEN, Bilal EXPIRED
        buy(ahmed, quarterly, sixWeeksAgo, "CARD", "TX-100001");
        Membership ayeshaMs = buy(ayesha, monthly, today.minusDays(10), "CASH", "CASH");
        ayeshaMs.applyAction(Membership.FREEZE, "Travelling", today, today.plusMonths(1));
        buy(bilal, monthly, today.minusMonths(3), "CARD", "TX-100002");

        ahmed.assignTrainer(ali, sixWeeksAgo, null);
        ayesha.assignTrainer(ali, today.minusDays(10), null);
        bilal.assignTrainer(sana, today.minusMonths(3), null);

        // Ahmed: weekly weights, an active goal, an active plan, 6 weeks of workouts, meals and visits
        for (int week = 0; week <= 6; week++) {
            ahmed.addMeasurement(sixWeeksAgo.plusWeeks(week), 88 - 0.5 * week);
        }
        // restore constructor: createdOn must be in the past so the finish date can be estimated
        new FitnessGoal(Ids.next("fitness_goals"), ahmed, FitnessGoal.WEIGHT_LOSS, 88, 80, today.plusWeeks(10),
                FitnessGoal.ACTIVE, sixWeeksAgo, false);

        TrainingPlan plan = ali.createPlan(ahmed, TrainingPlan.BOTH);
        plan.addPlanExercise(1, ex.get("Bench Press"), 4, 8, 90);
        plan.addPlanExercise(1, ex.get("Barbell Row"), 4, 8, 90);
        plan.addPlanExercise(1, ex.get("Push-up"), 3, 15, 60);
        plan.addPlanExercise(2, ex.get("Squat"), 4, 8, 120);
        plan.addPlanExercise(2, ex.get("Lunges"), 3, 12, 60);
        plan.addPlanExercise(2, ex.get("Plank"), 3, 1, 60);
        plan.addPlanExercise(3, ex.get("Deadlift"), 3, 5, 150);
        plan.addPlanExercise(3, ex.get("Overhead Press"), 4, 8, 90);
        plan.addPlanExercise(3, ex.get("Pull-up"), 3, 8, 90);
        plan.setFoodTargets(2200, 150, 230, 70);
        plan.schedule(sixWeeksAgo, today.plusWeeks(6));
        ahmed.assignPlan(plan);
        ahmed.getCurrentPlan(); // BR-20: start date has passed, so the plan becomes ACTIVE

        Map<String, Double> startWeight = Map.of("Bench Press", 50.0, "Barbell Row", 45.0, "Squat", 60.0,
                "Lunges", 20.0, "Deadlift", 80.0, "Overhead Press", 30.0);
        for (LocalDate day = sixWeeksAgo; day.isBefore(today); day = day.plusDays(1)) {
            int planDay = switch (day.getDayOfWeek()) {
                case MONDAY -> 1;
                case WEDNESDAY -> 2;
                case FRIDAY -> 3;
                default -> 0;
            };
            if (planDay > 0) {
                long week = ChronoUnit.WEEKS.between(sixWeeksAgo, day);
                WorkoutLog log = ahmed.createWorkoutLog(day);
                for (PlanExercise pe : plan.getPlanExercises()) {
                    if (pe.getDayNumber() == planDay) {
                        double base = startWeight.getOrDefault(pe.getExercise().getName(), 0.0);
                        log.addEntry(pe.getExercise(), pe.getSets(), pe.getReps(), base == 0 ? 0 : base + 2.5 * week);
                    }
                }
                log.setNotes("Plan day " + planDay);
                log.complete();
                visit(attendance, ahmed, day, 18, 0, 75);
            }
            meal(ahmed, day, MealLog.BREAKFAST, food.get("Paratha"), 1, food.get("Omelette"), 1, food.get("Chai"), 1);
            if (day.getDayOfWeek() == DayOfWeek.SUNDAY) {
                meal(ahmed, day, MealLog.LUNCH, food.get("Chicken Biryani"), 1, food.get("Lassi"), 1, null, 0);
            } else {
                meal(ahmed, day, MealLog.LUNCH, food.get("Roti"), 2, food.get("Daal"), 1, food.get("Mixed Salad"), 1);
            }
            meal(ahmed, day, MealLog.DINNER, food.get("Roti"), 2, food.get("Chicken Karahi"), 1, null, 0);
        }

        Feedback feedback = ali.createFeedback(ahmed, Feedback.WORKOUT, Feedback.PRAISE);
        feedback.setMessage("Great consistency this month, Ahmed. Keep adding 2.5 kg to your main lifts each week.");
        feedback.markSent();
        ahmed.addFeedback(feedback);

        // Other visits so reports show data (nobody is checked in today: UC-12 demo starts clean)
        for (LocalDate day = sixWeeksAgo; day.isBefore(today); day = day.plusDays(1)) {
            if (day.getDayOfWeek() != DayOfWeek.SUNDAY) {
                visit(attendance, ali, day, 8, 0, 360);
                visit(attendance, sana, day, 15, 0, 360);
            }
        }
        for (LocalDate day = today.minusDays(10); day.isBefore(today); day = day.plusDays(2)) {
            visit(attendance, ayesha, day, 7, 30, 60);
        }
        for (LocalDate day = today.minusMonths(3); day.isBefore(today.minusMonths(2)); day = day.plusDays(3)) {
            visit(attendance, bilal, day, 19, 0, 50);
        }

        // This week's timetable
        GymArea mainFloor = timetable.addArea("Main Floor", 40);
        GymArea cardioZone = timetable.addArea("Cardio Zone", 25);
        GymArea studioA = timetable.addArea("Studio A", 20);
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        for (int i = 0; i < 6; i++) {
            LocalDate day = monday.plusDays(i);
            entry(timetable, ScheduleEntry.SHIFT, ali, mainFloor, day, 8, 14, 40);
            if (i % 2 == 0) {
                entry(timetable, ScheduleEntry.CLASS, sana, cardioZone, day, 18, 19, 20);
            } else {
                entry(timetable, ScheduleEntry.SESSION, ali, studioA, day, 17, 18, 10);
            }
        }

        notifier.notify(ahmed, "Ali Raza sent you feedback (workout, praise): " + feedback.getMessage());
        notifier.notify(ayesha, "Your membership is frozen until " + today.plusMonths(1) + ".");
        plans.save();
        library.save();
        foods.save();
        users.save();
        timetable.save();
        attendance.save();
    }

    private static Membership buy(Member member, MembershipPlan plan, LocalDate start, String method, String txId) {
        Membership membership = member.addMembership(plan);
        // restore constructor: the payment date must be the (past) start date
        new Payment(Ids.next("payments"), membership, plan.getPrice(), method, start, Payment.APPROVED, txId);
        membership.activate(start);
        return membership;
    }

    private static void meal(Member member, LocalDate day, String type, Food a, double pa, Food b, double pb,
                             Food c, double pc) {
        MealLog log = member.createMealLog(day, type);
        log.addItem(a, pa);
        log.addItem(b, pb);
        if (c != null) {
            log.addItem(c, pc);
        }
        log.complete();
    }

    private static void visit(AttendanceRegistry attendance, User person, LocalDate day, int hour, int minute,
                              int minutes) {
        AttendanceRecord record = attendance.createCheckIn(person, day.atTime(hour, minute));
        record.checkOut(day.atTime(hour, minute).plusMinutes(minutes));
    }

    private static void entry(Timetable timetable, String type, Trainer trainer, GymArea area, LocalDate day,
                              int from, int to, int capacity) {
        timetable.addEntry(timetable.createEntry(type, trainer, area, day, LocalTime.of(from, 0), LocalTime.of(to, 0),
                capacity));
    }

    private static Map<String, Exercise> exercises(ExerciseLibrary library) {
        String[][] rows = {
                {"Bench Press", "STRENGTH"}, {"Squat", "STRENGTH"}, {"Deadlift", "STRENGTH"},
                {"Overhead Press", "STRENGTH"}, {"Barbell Row", "STRENGTH"}, {"Pull-up", "STRENGTH"},
                {"Push-up", "STRENGTH"}, {"Lat Pulldown", "STRENGTH"}, {"Leg Press", "STRENGTH"},
                {"Bicep Curl", "STRENGTH"}, {"Tricep Dip", "STRENGTH"}, {"Lunges", "STRENGTH"},
                {"Plank", "CORE"}, {"Treadmill Run", "CARDIO"}, {"Cycling", "CARDIO"},
                {"Rowing Machine", "CARDIO"}, {"Jump Rope", "CARDIO"}, {"Burpees", "CARDIO"},
                {"Yoga Flow", "FLEXIBILITY"}, {"Stretching", "FLEXIBILITY"}};
        Map<String, Exercise> byName = new HashMap<>();
        for (String[] row : rows) {
            byName.put(row[0], library.addCustomExercise(row[0], row[1]));
        }
        return byName;
    }

    /** Values per serving: kcal, protein, carbs, fat. */
    private static Map<String, Food> foods(FoodCatalog catalog) {
        Map<String, Food> f = new HashMap<>();
        food(catalog, f, "Roti", "1 piece", 120, 3, 25, 1);
        food(catalog, f, "Paratha", "1 piece", 260, 5, 32, 12);
        food(catalog, f, "Daal", "1 bowl", 180, 12, 28, 3);
        food(catalog, f, "Chicken Karahi", "1 bowl", 380, 30, 8, 25);
        food(catalog, f, "Chicken Biryani", "1 plate", 500, 25, 60, 18);
        food(catalog, f, "Chana", "1 bowl", 270, 14, 45, 4);
        food(catalog, f, "Lassi", "1 glass", 220, 8, 30, 7);
        food(catalog, f, "Chai", "1 cup", 90, 3, 12, 3);
        food(catalog, f, "Boiled Egg", "1 egg", 78, 6, 0.6, 5);
        food(catalog, f, "Omelette", "2 eggs", 190, 13, 2, 14);
        food(catalog, f, "White Rice", "1 cup", 205, 4, 45, 0.4);
        food(catalog, f, "Brown Rice", "1 cup", 215, 5, 45, 1.8);
        food(catalog, f, "Chicken Breast", "100 g", 165, 31, 0, 3.6);
        food(catalog, f, "Grilled Fish", "100 g", 150, 26, 0, 5);
        food(catalog, f, "Beef Qeema", "1 bowl", 350, 26, 6, 25);
        food(catalog, f, "Aloo Gobi", "1 bowl", 180, 4, 22, 9);
        food(catalog, f, "Palak Paneer", "1 bowl", 300, 14, 10, 23);
        food(catalog, f, "Nihari", "1 bowl", 450, 30, 10, 32);
        food(catalog, f, "Haleem", "1 bowl", 350, 22, 30, 15);
        food(catalog, f, "Samosa", "1 piece", 260, 5, 30, 14);
        food(catalog, f, "Banana", "1 medium", 105, 1.3, 27, 0.4);
        food(catalog, f, "Apple", "1 medium", 95, 0.5, 25, 0.3);
        food(catalog, f, "Dates", "3 pieces", 200, 1.8, 54, 0.2);
        food(catalog, f, "Oats", "1 cup cooked", 160, 6, 27, 3);
        food(catalog, f, "Milk", "1 glass", 150, 8, 12, 8);
        food(catalog, f, "Yogurt", "1 cup", 150, 9, 11, 8);
        food(catalog, f, "Peanut Butter", "2 tbsp", 190, 8, 7, 16);
        food(catalog, f, "Whey Protein", "1 scoop", 120, 24, 3, 1.5);
        food(catalog, f, "Mixed Salad", "1 bowl", 60, 2, 10, 1);
        food(catalog, f, "Fruit Chaat", "1 bowl", 150, 2, 36, 0.5);
        return f;
    }

    private static void food(FoodCatalog catalog, Map<String, Food> byName, String name, String serving,
                             double calories, double protein, double carbs, double fat) {
        Food food = new Food(name, serving, calories, protein, carbs, fat);
        catalog.addFood(food);
        byName.put(name, food);
    }
}
