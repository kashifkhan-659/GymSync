package com.gymsync.ui.member;

import com.gymsync.bl.controller.WorkoutController;
import com.gymsync.bl.domain.Exercise;
import com.gymsync.bl.domain.ProgressSummary;
import com.gymsync.ui.Dialogs;
import com.gymsync.ui.Form;
import com.gymsync.ui.Format;
import com.gymsync.ui.Theme;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * UC-03 screen: From my plan / Custom workout (3a), add exercises with a running total, submit.
 */
public class LogWorkoutScreen extends JPanel {

    private final WorkoutController controller;
    private final List<Exercise> exercises = new ArrayList<>();
    private final JComboBox<String> exerciseBox = new JComboBox<>();
    private final JTextField sets = new JTextField("3", 4);
    private final JTextField reps = new JTextField("10", 4);
    private final JTextField weight = new JTextField("0", 6);
    private final JTextField notes = new JTextField(30);
    private final JLabel totals = new JLabel("Total volume 0 kg, about 0 kcal");
    private final DefaultTableModel entries = new DefaultTableModel(new Object[]{"Exercise", "Sets", "Reps", "Weight (kg)"}, 0);
    private final List<JComponent> logging = new ArrayList<>();

    public LogWorkoutScreen(WorkoutController controller) {
        super(new BorderLayout());
        this.controller = controller;
        controller.selectLogWorkout(); // steps 1-2

        JRadioButton fromPlan = new JRadioButton("From my plan", controller.hasPlan());
        JRadioButton custom = new JRadioButton("Custom workout", !controller.hasPlan());
        fromPlan.setEnabled(controller.hasPlan()); // 3a
        ButtonGroup group = new ButtonGroup();
        group.add(fromPlan);
        group.add(custom);
        JButton start = new JButton("Start workout");
        JPanel options = new JPanel(new FlowLayout(FlowLayout.LEFT));
        options.add(fromPlan);
        options.add(custom);
        options.add(start);
        if (!controller.hasPlan()) {
            options.add(new JLabel("No plan assigned yet: custom workout only."));
        }

        JButton add = new JButton("Add exercise");
        JButton newExercise = new JButton("New exercise...");
        JButton submit = Theme.primary(new JButton("Submit workout"));
        JTable table = new JTable(entries);
        table.setDefaultEditor(Object.class, null);
        JScrollPane tablePane = new JScrollPane(table);
        tablePane.setPreferredSize(new Dimension(500, 140));
        logging.addAll(List.of(exerciseBox, sets, reps, weight, add, newExercise, notes, submit));
        logging.forEach(c -> c.setEnabled(false));

        start.addActionListener(e -> Dialogs.attempt(this, () -> {
            String type = fromPlan.isSelected() ? WorkoutController.FROM_PLAN : WorkoutController.CUSTOM;
            exercises.addAll(controller.chooseWorkoutType(type)); // steps 3-4
            exercises.forEach(x -> exerciseBox.addItem(x.getName()));
            logging.forEach(c -> c.setEnabled(true));
            List.of(fromPlan, custom, start).forEach(c -> c.setEnabled(false));
        }));
        add.addActionListener(e -> addExercise());
        newExercise.addActionListener(e -> newExercise());
        submit.addActionListener(e -> Dialogs.attempt(this, () -> {
            ProgressSummary week = controller.submitWorkout(notes.getText()); // steps 7-8
            logging.forEach(c -> c.setEnabled(false));
            Dialogs.info(this, "Workout saved.\nThis week: " + Format.number(week.getWorkoutsPerWeek())
                    + " workout(s), training volume " + Format.number(week.getTrainingVolume()) + " kg.");
        }));

        add(Form.title("Log Workout - " + LocalDate.now()), BorderLayout.NORTH);
        add(new Form().row(options).add("Exercise", exerciseBox).add("Sets", sets).add("Reps", reps)
                .add("Weight (kg, 0 = body weight)", weight).row(row(add, newExercise)).row(tablePane).row(totals)
                .add("Notes", notes).row(submit), BorderLayout.CENTER);
    }

    private void addExercise() {
        Dialogs.attempt(this, () -> {
            Exercise ex = exercises.get(exerciseBox.getSelectedIndex());
            double volume = controller.enterExercise(ex.getExerciseId(), Form.whole(sets, "sets"),
                    Form.whole(reps, "reps"), Form.number(weight, "weight")); // steps 5-6
            entries.addRow(new Object[]{ex.getName(), sets.getText(), reps.getText(), weight.getText()});
            totals.setText("Total volume " + Format.number(volume) + " kg, about "
                    + Format.number(controller.getEstimatedCalories()) + " kcal");
        });
    }

    private void newExercise() { // 5a
        String name = JOptionPane.showInputDialog(this, "Name of the new exercise:");
        if (name == null) {
            return;
        }
        Dialogs.attempt(this, () -> {
            Exercise ex = controller.addCustomExercise(name, "CUSTOM");
            exercises.add(ex);
            exerciseBox.addItem(ex.getName());
            exerciseBox.setSelectedIndex(exercises.size() - 1);
        });
    }

    private static JPanel row(JComponent... components) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        for (JComponent c : components) {
            row.add(c);
        }
        return row;
    }
}
