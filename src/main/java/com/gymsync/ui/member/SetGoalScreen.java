package com.gymsync.ui.member;

import com.gymsync.bl.controller.GoalController;
import com.gymsync.bl.domain.FitnessGoal;
import com.gymsync.ui.Dialogs;
import com.gymsync.ui.Form;
import com.gymsync.ui.Format;
import com.gymsync.ui.Theme;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.time.LocalDate;

/**
 * UC-02 screen: goal type, target, date; warning with a safer target when unrealistic (6b).
 */
public class SetGoalScreen extends JPanel {

    private final GoalController controller;
    private final JComboBox<String> type = new JComboBox<>(GoalController.GOAL_TYPES.toArray(String[]::new));
    private final JLabel current = new JLabel("-");
    private final JTextField target = new JTextField(8);
    private final JTextField targetDate = new JTextField(LocalDate.now().plusWeeks(8).toString(), 10);
    private final JLabel summary = new JLabel(" ");
    private final JButton useSuggested = new JButton("Use the safer target");
    private final JButton confirm = Theme.primary(new JButton("Confirm goal"));

    public SetGoalScreen(GoalController controller) {
        super(new BorderLayout());
        this.controller = controller;
        controller.selectSetFitnessGoal(); // steps 1-2

        JButton submit = new JButton("Check goal");
        useSuggested.setVisible(false);
        confirm.setEnabled(false);
        type.addActionListener(e -> selectType());
        submit.addActionListener(e -> submit());
        useSuggested.addActionListener(e -> {
            target.setText(Format.number(controller.getSuggestedTarget()));
            submit();
        });
        confirm.addActionListener(e -> Dialogs.attempt(this, () -> {
            controller.confirmGoal(); // steps 7-8
            confirm.setEnabled(false);
            useSuggested.setVisible(false);
            Dialogs.info(this, "Goal saved as Active. Your trainer can see it"
                    + (controller.isRealistic() ? "." : ", marked as ambitious."));
        }));

        add(Form.title("Set Fitness Goal"), BorderLayout.NORTH);
        add(new Form().add("Goal type", type).add("Current value", current).add("Target value", target)
                .add("Target date", targetDate).row(submit).row(summary).row(useSuggested).row(confirm), BorderLayout.CENTER);
        selectType();
    }

    private void selectType() {
        confirm.setEnabled(false);
        useSuggested.setVisible(false);
        summary.setText(" ");
        Dialogs.attempt(this, () -> current.setText(Format.number(
                controller.selectGoalType(type.getItemAt(type.getSelectedIndex()))))); // steps 3-4
    }

    private void submit() {
        Dialogs.attempt(this, () -> {
            FitnessGoal g = controller.submitGoal(Form.number(target, "the target"),
                    Form.date(targetDate, "the target date")); // steps 5-6
            String text = g.getGoalType() + ": from " + Format.number(g.getStartValue()) + " to "
                    + Format.number(g.getTargetValue()) + " by " + Format.date(g.getTargetDate()) + ".";
            useSuggested.setVisible(!controller.isRealistic());
            summary.setText(controller.isRealistic() ? text
                    : "<html>" + text + "<br><b>Warning:</b> this target is not realistic. A safer target is "
                    + Format.number(controller.getSuggestedTarget()) + ". Use it, or confirm to keep yours "
                    + "(your trainer will be told).</html>");
            confirm.setEnabled(true);
        });
    }
}
