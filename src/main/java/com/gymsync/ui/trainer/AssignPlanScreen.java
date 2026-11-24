package com.gymsync.ui.trainer;

import com.gymsync.bl.controller.PlanController;
import com.gymsync.bl.domain.Exercise;
import com.gymsync.bl.domain.FitnessGoal;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.PlanExercise;
import com.gymsync.bl.domain.ProgressSummary;
import com.gymsync.bl.domain.TrainingPlan;
import com.gymsync.ui.Dialogs;
import com.gymsync.ui.Form;
import com.gymsync.ui.Format;
import com.gymsync.ui.Theme;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * UC-06 screen: pick an assigned member (2a), plan type + source, day-by-day exercises, food targets
 * (checked: 8a), dates, confirm.
 */
public class AssignPlanScreen extends JPanel {

    private final PlanController controller;
    private final List<Member> members;
    private final List<Exercise> exercises;
    private final JLabel memberSummary = new JLabel(" ");
    private final JComboBox<String> planType = new JComboBox<>(PlanController.PLAN_TYPES.toArray(String[]::new));
    private final JComboBox<String> planSource = new JComboBox<>(PlanController.PLAN_SOURCES.toArray(String[]::new));
    private final JComboBox<String> exerciseBox = new JComboBox<>();
    private final JTextField day = new JTextField("1", 3);
    private final JTextField sets = new JTextField("3", 3);
    private final JTextField reps = new JTextField("10", 3);
    private final JTextField rest = new JTextField("60", 4);
    private final JTextField calories = new JTextField("0", 6);
    private final JTextField protein = new JTextField("0", 6);
    private final JTextField carbs = new JTextField("0", 6);
    private final JTextField fat = new JTextField("0", 6);
    private final JTextField start = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField end = new JTextField(LocalDate.now().plusWeeks(6).toString(), 10);
    private final JLabel planSummary = new JLabel(" ");
    private final DefaultTableModel rows = new DefaultTableModel(new Object[]{"Day", "Exercise", "Sets", "Reps", "Rest (s)"}, 0);
    private final List<JComponent> planPart = new ArrayList<>();
    private final JButton confirm = Theme.primary(new JButton("Confirm assignment"));

    public AssignPlanScreen(PlanController controller) {
        super(new BorderLayout());
        this.controller = controller;
        members = controller.getAssignedMembers();
        exercises = controller.getExercises();
        exercises.forEach(e -> exerciseBox.addItem(e.getName()));

        JComboBox<String> memberBox = new JComboBox<>(members.stream().map(Member::getName).toArray(String[]::new));
        JButton selectMember = new JButton("Select member");
        JButton create = new JButton("Create plan");
        JButton addExercise = new JButton("Add exercise");
        JButton check = new JButton("Check plan");
        JTable table = new JTable(rows);
        table.setDefaultEditor(Object.class, null);
        JScrollPane tablePane = new JScrollPane(table);
        tablePane.setPreferredSize(new Dimension(500, 140));
        planPart.addAll(List.of(planType, planSource, create));
        planPart.forEach(c -> c.setEnabled(false));
        List<JComponent> editor = List.of(exerciseBox, day, sets, reps, rest, addExercise, calories, protein, carbs, fat, check);
        editor.forEach(c -> c.setEnabled(false));
        confirm.setEnabled(false);
        JTextField memberId = new JTextField(6); // any ID can be typed; the controller denies unassigned ones (2a)

        selectMember.addActionListener(e -> Dialogs.attempt(this, () -> {
            if (memberId.getText().isBlank() && members.isEmpty()) {
                Dialogs.error(this, "Choose a member, or type a member ID.");
                return;
            }
            controller.selectAssignPlan(memberId.getText().isBlank()
                    ? members.get(memberBox.getSelectedIndex()).getUserId()
                    : Form.whole(memberId, "the member ID")); // steps 1-2
            memberSummary.setText(summaryText());
            planPart.forEach(c -> c.setEnabled(true));
        }));
        create.addActionListener(e -> Dialogs.attempt(this, () -> {
            TrainingPlan p = controller.choosePlanType(planType.getItemAt(planType.getSelectedIndex()),
                    planSource.getItemAt(planSource.getSelectedIndex())); // steps 3-4
            rows.setRowCount(0);
            p.getPlanExercises().forEach(this::addRow);
            calories.setText(Format.number(p.getDailyCalorieTarget()));
            protein.setText(Format.number(p.getProteinTarget()));
            carbs.setText(Format.number(p.getCarbsTarget()));
            fat.setText(Format.number(p.getFatTarget()));
            editor.forEach(c -> c.setEnabled(true));
            List.of(memberBox, memberId, selectMember, planType, planSource, create).forEach(c -> c.setEnabled(false));
        }));
        addExercise.addActionListener(e -> Dialogs.attempt(this, () -> {
            Exercise ex = exercises.get(exerciseBox.getSelectedIndex());
            controller.addExercise(Form.whole(day, "the day"), ex.getExerciseId(), Form.whole(sets, "sets"),
                    Form.whole(reps, "reps"), Form.whole(rest, "rest seconds")); // steps 5-6
            rows.addRow(new Object[]{day.getText(), ex.getName(), sets.getText(), reps.getText(), rest.getText()});
            confirm.setEnabled(false); // check again after changes
        }));
        check.addActionListener(e -> Dialogs.attempt(this, () -> {
            double kcal = Form.number(calories, "calories");
            controller.setFoodTargets(kcal, Form.number(protein, "protein"),
                    Form.number(carbs, "carbs"), Form.number(fat, "fat")); // steps 7-8
            planSummary.setText("Plan accepted: " + rows.getRowCount() + " exercise(s)"
                    + (kcal > 0 ? ", " + Format.number(kcal) + " kcal a day" : "") + ". Set the dates and confirm.");
            confirm.setEnabled(true);
        }));
        confirm.addActionListener(e -> Dialogs.attempt(this, () -> {
            controller.confirmAssignment(Form.date(start, "the start date"), Form.date(end, "the end date")); // 9-11
            confirm.setEnabled(false);
            editor.forEach(c -> c.setEnabled(false));
            Dialogs.info(this, "Plan assigned to " + controller.getMember().getName()
                    + ". It becomes active on " + start.getText() + " and the member has been notified.");
        }));

        add(Form.title("Assign Workout and Nutrition Plan"), BorderLayout.NORTH);
        add(new Form()
                .add("Member", members.isEmpty() ? new JLabel("You have no assigned members yet.") : memberBox)
                .add("or member ID", memberId)
                .row(selectMember).row(memberSummary)
                .add("Plan type", planType).add("Source", planSource).row(create)
                .add("Exercise", exerciseBox).add("Day", day).add("Sets", sets).add("Reps", reps)
                .add("Rest (seconds)", rest).row(addExercise).row(tablePane)
                .add("Calories (kcal/day)", calories).add("Protein (g)", protein).add("Carbs (g)", carbs)
                .add("Fat (g)", fat).row(check).row(planSummary)
                .add("Start date", start).add("End date", end).row(confirm), BorderLayout.CENTER);
    }

    private void addRow(PlanExercise pe) {
        rows.addRow(new Object[]{pe.getDayNumber(), pe.getExercise().getName(), pe.getSets(), pe.getReps(), pe.getRestSeconds()});
    }

    private String summaryText() {
        FitnessGoal goal = controller.getGoal();
        ProgressSummary week = controller.getRecentProgress();
        TrainingPlan current = controller.getCurrentPlan();
        return "<html>Goal: " + (goal == null ? "none"
                : goal.getGoalType() + " " + Format.number(goal.getStartValue()) + " to "
                + Format.number(goal.getTargetValue()) + " by " + goal.getTargetDate()
                + (goal.isFlaggedForTrainer() ? " <b>(marked: target may not be realistic)</b>" : ""))
                + "<br>Last 7 days: " + Format.number(week.getWorkoutsPerWeek()) + " workout(s) a week, volume "
                + Format.number(week.getTrainingVolume()) + " kg, average " + Format.number(week.getAvgDailyCalories())
                + " kcal a day<br>Current plan: " + (current == null ? "none"
                : current.getPlanType() + " until " + current.getEndDate()) + "</html>";
    }
}
