package com.gymsync.bl.controller;

import com.gymsync.bl.domain.Exercise;
import com.gymsync.bl.domain.FitnessGoal;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.ProgressSummary;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.domain.TrainingPlan;
import com.gymsync.bl.registry.ExerciseLibrary;
import com.gymsync.bl.registry.UserRegistry;
import com.gymsync.bl.service.INotificationService;

import java.time.LocalDate;
import java.util.List;

/**
 * GRASP Controller for UC-06 Assign Workout and Nutrition Plan (SD uc06a, uc06b).
 */
public class PlanController {

    public static final List<String> PLAN_TYPES = List.of(TrainingPlan.WORKOUT, TrainingPlan.NUTRITION, TrainingPlan.BOTH);
    public static final List<String> PLAN_SOURCES = List.of(TrainingPlan.NEW, TrainingPlan.TEMPLATE, TrainingPlan.COPY_PREVIOUS);

    private final Trainer trainer;
    private Member member;
    private TrainingPlan plan;
    private TrainingPlan currentPlan;
    private FitnessGoal goal;
    private ProgressSummary recentProgress;

    private final ExerciseLibrary library;
    private final INotificationService notifier;
    private final UserRegistry users;

    // addition (§11.8b): UserRegistry is needed only for save() (architecture §9)
    public PlanController(Trainer trainer, ExerciseLibrary library, INotificationService notifier, UserRegistry users) {
        this.trainer = trainer;
        this.library = library;
        this.notifier = notifier;
        this.users = users;
    }

    // SD UC-06 steps 1-2 (uc06a)
    public void selectAssignPlan(int memberId) {
        Member m = trainer.findAssignedMember(memberId);
        if (m == null) { // break 2a
            throw new GymSyncException("Access denied: this member is not assigned to you.");
        }
        member = m;
        plan = null;
        goal = m.getActiveGoal();
        LocalDate today = LocalDate.now();
        recentProgress = m.buildProgressSummary(today.minusDays(7), today);
        currentPlan = m.getCurrentPlan();
    }

    // SD UC-06 steps 3-4 (uc06a)
    public TrainingPlan choosePlanType(String planType, String planSource) {
        if (member == null) {
            throw new GymSyncException("Choose a member first.");
        }
        TrainingPlan p = trainer.createPlan(member, planType);
        if (TrainingPlan.TEMPLATE.equals(planSource)) {
            TrainingPlan source = trainer.getTemplate(planType);
            p.copyFrom(source); // no template yet: the plan starts empty
        } else if (TrainingPlan.COPY_PREVIOUS.equals(planSource)) {
            p.copyFrom(currentPlan);
        } // NEW: the plan starts empty
        plan = p;
        return p;
    }

    // SD UC-06 steps 5-6 (uc06b)
    public void addExercise(int dayNumber, int exerciseId, int sets, int reps, int restSeconds) {
        if (plan == null) {
            throw new GymSyncException("Choose the plan type first.");
        }
        Exercise ex = library.findExercise(exerciseId);
        if (ex == null || dayNumber < 1 || sets < 1 || reps < 1 || restSeconds < 0) {
            throw new GymSyncException("Pick an exercise and use day 1 or later, at least 1 set and 1 rep, "
                    + "and 0 or more seconds of rest.");
        }
        plan.addPlanExercise(dayNumber, ex, sets, reps, restSeconds);
    }

    // SD UC-06 steps 7-8 (uc06b)
    public boolean setFoodTargets(double calories, double protein, double carbs, double fat) {
        if (plan == null) {
            throw new GymSyncException("Choose the plan type first.");
        }
        plan.setFoodTargets(calories, protein, carbs, fat);
        boolean valid = plan.validate();
        if (!valid) { // break 8a
            throw new GymSyncException("The plan is not accepted. A workout plan needs at least one exercise; "
                    + "a nutrition plan needs at least 1,200 kcal a day and no negative targets.");
        }
        return true;
    }

    // SD UC-06 steps 9-11 (uc06b)
    public void confirmAssignment(LocalDate startDate, LocalDate endDate) {
        if (plan == null || !plan.validate()) {
            throw new GymSyncException("Complete and check the plan first.");
        }
        try {
            plan.schedule(startDate, endDate);
        } catch (IllegalArgumentException e) {
            throw new GymSyncException(e.getMessage());
        }
        member.assignPlan(plan); // on the start date it becomes ACTIVE and the old plan is archived (BR-20)
        notifier.notify(member, trainer.getName() + " assigned you a new " + plan.getPlanType().toLowerCase()
                + " plan from " + startDate + " to " + endDate + ".");
        users.save(); // architecture §9
    }

    // ---- addition (§11.8): lists for the screen and multi-value returns (rule §5.3) ----

    public List<Member> getAssignedMembers() {
        return trainer.getAssignedMembers();
    }

    public List<Exercise> getExercises() {
        return library.getExercises();
    }

    public Member getMember() {
        return member;
    }

    public FitnessGoal getGoal() {
        return goal;
    }

    public ProgressSummary getRecentProgress() {
        return recentProgress;
    }

    public TrainingPlan getCurrentPlan() {
        return currentPlan;
    }
}
