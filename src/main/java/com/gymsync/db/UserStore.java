package com.gymsync.db;

import com.gymsync.bl.domain.Admin;
import com.gymsync.bl.domain.BodyMeasurement;
import com.gymsync.bl.domain.Exercise;
import com.gymsync.bl.domain.Feedback;
import com.gymsync.bl.domain.FitnessGoal;
import com.gymsync.bl.domain.Food;
import com.gymsync.bl.domain.Ids;
import com.gymsync.bl.domain.MealItem;
import com.gymsync.bl.domain.MealLog;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Membership;
import com.gymsync.bl.domain.MembershipPlan;
import com.gymsync.bl.domain.Payment;
import com.gymsync.bl.domain.PlanExercise;
import com.gymsync.bl.domain.Refund;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.domain.TrainerAssignment;
import com.gymsync.bl.domain.TrainingPlan;
import com.gymsync.bl.domain.WorkoutEntry;
import com.gymsync.bl.domain.WorkoutLog;
import com.gymsync.bl.domain.report.Report;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

/**
 * addition (§11.1): reads and snapshot-saves the tables owned by UserRegistry (architecture §6).
 * Unfinished work is not saved: DRAFT goals, workouts, meals and plans, and feedback never sent.
 */
public class UserStore {

    public record Loaded(List<Member> members, List<Trainer> trainers, List<Admin> admins) {
    }

    private static final String[] TABLES = {"members", "trainers", "admins", "memberships", "payments", "refunds",
            "fitness_goals", "body_measurements", "workout_logs", "workout_entries", "meal_logs", "meal_items",
            "trainer_assignments", "training_plans", "plan_exercises", "feedback", "reports"};

    private final Database db;

    public UserStore(Database db) {
        this.db = db;
    }

    public Loaded loadAll(IntFunction<MembershipPlan> findPlan, IntFunction<Exercise> findExercise,
                          IntFunction<Food> findFood) {
        Map<Integer, Member> members = new LinkedHashMap<>();
        Map<Integer, Trainer> trainers = new LinkedHashMap<>();
        Map<Integer, Admin> admins = new LinkedHashMap<>();
        db.transaction(c -> {
            Database.forEach(c, "SELECT * FROM members ORDER BY id", rs -> {
                int id = id("users", rs);
                members.put(id, new Member(id, rs.getString("name"), rs.getString("email"), rs.getString("phone"),
                        rs.getString("password_hash"), rs.getString("photo_path"), Database.date(rs, "date_of_birth")));
            });
            Database.forEach(c, "SELECT * FROM trainers ORDER BY id", rs -> {
                int id = id("users", rs);
                trainers.put(id, new Trainer(id, rs.getString("name"), rs.getString("email"), rs.getString("phone"),
                        rs.getString("password_hash"), rs.getString("photo_path"), rs.getString("specialty"),
                        rs.getInt("max_members"), rs.getString("status")));
            });
            Database.forEach(c, "SELECT * FROM admins ORDER BY id", rs -> {
                int id = id("users", rs);
                admins.put(id, new Admin(id, rs.getString("name"), rs.getString("email"), rs.getString("phone"),
                        rs.getString("password_hash"), rs.getString("photo_path"), rs.getString("access_level")));
            });

            Map<Integer, Membership> memberships = new HashMap<>();
            Database.forEach(c, "SELECT * FROM memberships ORDER BY id", rs -> {
                int id = id("memberships", rs);
                memberships.put(id, new Membership(id, members.get(rs.getInt("member_id")),
                        findPlan.apply(rs.getInt("plan_id")), Database.date(rs, "start_date"),
                        Database.date(rs, "end_date"), rs.getString("status"), Database.date(rs, "frozen_until")));
            });
            Map<Integer, Payment> payments = new HashMap<>();
            Database.forEach(c, "SELECT * FROM payments ORDER BY id", rs -> {
                int id = id("payments", rs);
                payments.put(id, new Payment(id, memberships.get(rs.getInt("membership_id")), rs.getDouble("amount"),
                        rs.getString("method"), Database.date(rs, "payment_date"), rs.getString("status"),
                        rs.getString("transaction_id")));
            });
            Database.forEach(c, "SELECT * FROM refunds ORDER BY id", rs ->
                    new Refund(id("refunds", rs), payments.get(rs.getInt("payment_id")), rs.getDouble("amount"),
                            Database.date(rs, "refund_date"), rs.getString("status")));

            Database.forEach(c, "SELECT * FROM fitness_goals ORDER BY id", rs ->
                    new FitnessGoal(id("fitness_goals", rs), members.get(rs.getInt("member_id")),
                            rs.getString("goal_type"), rs.getDouble("start_value"), rs.getDouble("target_value"),
                            Database.date(rs, "target_date"), rs.getString("status"), Database.date(rs, "created_on"),
                            rs.getInt("flagged") == 1));
            Database.forEach(c, "SELECT * FROM body_measurements ORDER BY id", rs ->
                    new BodyMeasurement(id("body_measurements", rs), members.get(rs.getInt("member_id")),
                            Database.date(rs, "date"), rs.getDouble("weight")));

            Map<Integer, WorkoutLog> workouts = new HashMap<>();
            Database.forEach(c, "SELECT * FROM workout_logs ORDER BY id", rs -> {
                int id = id("workout_logs", rs);
                workouts.put(id, new WorkoutLog(id, members.get(rs.getInt("member_id")), Database.date(rs, "date"),
                        rs.getString("notes"), rs.getDouble("total_volume"), rs.getDouble("calories_burned"),
                        rs.getString("status")));
            });
            Database.forEach(c, "SELECT * FROM workout_entries ORDER BY rowid", rs ->
                    new WorkoutEntry(workouts.get(rs.getInt("workout_id")), findExercise.apply(rs.getInt("exercise_id")),
                            rs.getInt("sets"), rs.getInt("reps"), rs.getDouble("weight"), rs.getInt("duration"),
                            rs.getDouble("distance")));

            Map<Integer, MealLog> meals = new HashMap<>();
            Database.forEach(c, "SELECT * FROM meal_logs ORDER BY id", rs -> {
                int id = id("meal_logs", rs);
                meals.put(id, new MealLog(id, members.get(rs.getInt("member_id")), Database.date(rs, "date"),
                        rs.getString("meal_type"), rs.getString("status")));
            });
            Database.forEach(c, "SELECT * FROM meal_items ORDER BY rowid", rs ->
                    new MealItem(meals.get(rs.getInt("meal_id")), findFood.apply(rs.getInt("food_id")),
                            rs.getDouble("portion_size")));

            Database.forEach(c, "SELECT * FROM trainer_assignments ORDER BY id", rs ->
                    new TrainerAssignment(id("trainer_assignments", rs), members.get(rs.getInt("member_id")),
                            trainers.get(rs.getInt("trainer_id")), Database.date(rs, "start_date"),
                            Database.date(rs, "end_date"), rs.getString("reason")));

            Map<Integer, TrainingPlan> plans = new HashMap<>();
            Database.forEach(c, "SELECT * FROM training_plans ORDER BY id", rs -> {
                int id = id("training_plans", rs);
                plans.put(id, new TrainingPlan(id, members.get(rs.getInt("member_id")),
                        trainers.get(rs.getInt("trainer_id")), rs.getString("plan_type"),
                        Database.date(rs, "start_date"), Database.date(rs, "end_date"), rs.getString("status"),
                        rs.getDouble("daily_calorie_target"), rs.getDouble("protein_target"),
                        rs.getDouble("carbs_target"), rs.getDouble("fat_target")));
            });
            Database.forEach(c, "SELECT * FROM plan_exercises ORDER BY rowid", rs ->
                    new PlanExercise(plans.get(rs.getInt("plan_id")), rs.getInt("day_number"),
                            findExercise.apply(rs.getInt("exercise_id")), rs.getInt("sets"), rs.getInt("reps"),
                            rs.getInt("rest_seconds")));

            Database.forEach(c, "SELECT * FROM feedback ORDER BY id", rs ->
                    new Feedback(id("feedback", rs), members.get(rs.getInt("member_id")),
                            trainers.get(rs.getInt("trainer_id")), rs.getString("topic"), rs.getString("feedback_type"),
                            rs.getString("message"), Database.dateTime(rs, "sent_time"), rs.getString("reply")));

            Database.forEach(c, "SELECT * FROM reports ORDER BY id", rs ->
                    admins.get(rs.getInt("admin_id")).addReport(Report.restore(id("reports", rs),
                            rs.getString("report_type"), Database.date(rs, "start_date"), Database.date(rs, "end_date"),
                            rs.getInt("plan_id"), rs.getInt("trainer_id"), rs.getString("member_group"),
                            Database.dateTime(rs, "generated_on"))));
        });
        return new Loaded(new ArrayList<>(members.values()), new ArrayList<>(trainers.values()),
                new ArrayList<>(admins.values()));
    }

    public void saveAll(List<Member> members, List<Trainer> trainers, List<Admin> admins) {
        db.transaction(c -> {
            Database.clear(c, TABLES);
            for (Member m : members) {
                Database.insert(c, "members", m.getUserId(), m.getName(), m.getEmail(), m.getPhone(),
                        m.getPasswordHash(), m.getPhotoPath(), Database.text(m.getDateOfBirth()));
                for (Membership ms : m.getMemberships()) {
                    Database.insert(c, "memberships", ms.getMembershipId(), m.getUserId(), ms.getPlan().getPlanId(),
                            Database.text(ms.getStartDate()), Database.text(ms.getEndDate()), ms.getStatus(),
                            Database.text(ms.getFrozenUntil()));
                    for (Payment p : ms.getPaymentHistory()) {
                        Database.insert(c, "payments", p.getPaymentId(), ms.getMembershipId(), p.getAmount(),
                                p.getMethod(), Database.text(p.getPaymentDate()), p.getStatus(), p.getTransactionId());
                        Refund r = p.getRefund();
                        if (r != null) {
                            Database.insert(c, "refunds", r.getRefundId(), p.getPaymentId(), r.getAmount(),
                                    Database.text(r.getRefundDate()), r.getStatus());
                        }
                    }
                }
                for (FitnessGoal g : m.getGoals()) {
                    if (!FitnessGoal.DRAFT.equals(g.getStatus())) {
                        Database.insert(c, "fitness_goals", g.getGoalId(), m.getUserId(), g.getGoalType(),
                                g.getStartValue(), g.getTargetValue(), Database.text(g.getTargetDate()), g.getStatus(),
                                Database.text(g.getCreatedOn()), g.isFlaggedForTrainer() ? 1 : 0);
                    }
                }
                for (BodyMeasurement b : m.getMeasurements()) {
                    Database.insert(c, "body_measurements", b.getMeasurementId(), m.getUserId(),
                            Database.text(b.getDate()), b.getWeight());
                }
                for (WorkoutLog w : m.getWorkoutLogs()) {
                    if (w.isComplete()) {
                        Database.insert(c, "workout_logs", w.getWorkoutId(), m.getUserId(), Database.text(w.getDate()),
                                w.getNotes(), w.getTotalVolume(), w.getCaloriesBurned(), w.getStatus());
                        for (WorkoutEntry e : w.getEntries()) {
                            Database.insert(c, "workout_entries", w.getWorkoutId(), e.getExercise().getExerciseId(),
                                    e.getSets(), e.getReps(), e.getWeight(), e.getDuration(), e.getDistance());
                        }
                    }
                }
                for (MealLog meal : m.getMealLogs()) {
                    if (meal.isComplete()) {
                        Database.insert(c, "meal_logs", meal.getMealId(), m.getUserId(), Database.text(meal.getDate()),
                                meal.getMealType(), meal.getStatus());
                        for (MealItem item : meal.getItems()) {
                            Database.insert(c, "meal_items", meal.getMealId(), item.getFood().getFoodId(),
                                    item.getPortionSize());
                        }
                    }
                }
                for (TrainerAssignment a : m.getAssignments()) {
                    Database.insert(c, "trainer_assignments", a.getAssignmentId(), m.getUserId(),
                            a.getTrainer().getUserId(), Database.text(a.getStartDate()), Database.text(a.getEndDate()),
                            a.getReason());
                }
            }
            for (Trainer t : trainers) {
                Database.insert(c, "trainers", t.getUserId(), t.getName(), t.getEmail(), t.getPhone(),
                        t.getPasswordHash(), t.getPhotoPath(), t.getSpecialty(), t.getMaxMembers(), t.getStatus());
                for (TrainingPlan p : t.getCreatedPlans()) {
                    if (!TrainingPlan.DRAFT.equals(p.getStatus())) {
                        Database.insert(c, "training_plans", p.getPlanId(), p.getMember().getUserId(), t.getUserId(),
                                p.getPlanType(), Database.text(p.getStartDate()), Database.text(p.getEndDate()),
                                p.getStatus(), p.getDailyCalorieTarget(), p.getProteinTarget(), p.getCarbsTarget(),
                                p.getFatTarget());
                        for (PlanExercise pe : p.getPlanExercises()) {
                            Database.insert(c, "plan_exercises", p.getPlanId(), pe.getExercise().getExerciseId(),
                                    pe.getDayNumber(), pe.getSets(), pe.getReps(), pe.getRestSeconds());
                        }
                    }
                }
                for (Feedback f : t.getGivenFeedback()) {
                    if (f.getSentTime() != null) {
                        Database.insert(c, "feedback", f.getFeedbackId(), f.getMember().getUserId(), t.getUserId(),
                                f.getTopic(), f.getFeedbackType(), f.getMessage(), Database.text(f.getSentTime()),
                                f.getReply());
                    }
                }
            }
            for (Admin a : admins) {
                Database.insert(c, "admins", a.getUserId(), a.getName(), a.getEmail(), a.getPhone(),
                        a.getPasswordHash(), a.getPhotoPath(), a.getAccessLevel());
                for (Report r : a.getReports()) {
                    Database.insert(c, "reports", r.getReportId(), a.getUserId(), r.getReportType(),
                            Database.text(r.getStartDate()), Database.text(r.getEndDate()), r.getPlanId(),
                            r.getTrainerId(), r.getMemberGroup(), Database.text(r.getGeneratedOn()));
                }
            }
        });
    }

    private static int id(String table, ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        Ids.seed(table, id);
        return id;
    }
}
