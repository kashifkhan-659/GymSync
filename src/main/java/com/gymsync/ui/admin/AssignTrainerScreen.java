package com.gymsync.ui.admin;

import com.gymsync.bl.controller.TrainerAssignmentController;
import com.gymsync.bl.domain.FitnessGoal;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.domain.TrainerAssignment;
import com.gymsync.bl.domain.User;
import com.gymsync.ui.Dialogs;
import com.gymsync.ui.Form;
import com.gymsync.ui.Theme;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * UC-08 screen: search the member (1a), see the active trainers with members and presence today,
 * select one (6a: absent or full needs a reason), confirm with dates.
 */
public class AssignTrainerScreen extends JPanel {

    private final JLabel profile = new JLabel(" ");
    private final JLabel check = new JLabel(" ");
    private final DefaultTableModel trainerRows =
            new DefaultTableModel(new Object[]{"Trainer", "Specialty", "Members", "Present today"}, 0);
    private final List<Trainer> trainers = new ArrayList<>();
    private Member member;
    private boolean refusedBefore; // 6a happened: the confirmed trainer is a substitute

    public AssignTrainerScreen(TrainerAssignmentController controller) {
        super(new BorderLayout());
        JTextField keyword = new JTextField(16);
        JButton search = new JButton("Search");
        JButton view = new JButton("View trainers");
        JButton select = new JButton("Select trainer");
        JButton confirm = Theme.primary(new JButton("Confirm assignment"));
        JTextField start = new JTextField(LocalDate.now().toString(), 10);
        JTextField end = new JTextField(10);
        JTextField reason = new JTextField(30);
        JTable table = AdminHome.table(trainerRows);
        List.of(view, select, confirm).forEach(b -> b.setEnabled(false));

        search.addActionListener(e -> Dialogs.attempt(this, () -> {
            member = controller.searchMember(keyword.getText()); // steps 1-2
            FitnessGoal goal = controller.getGoal();
            Trainer current = controller.getCurrentTrainer();
            profile.setText("<html><b>" + member.getName() + "</b> (ID " + member.getUserId() + ", " + member.getPhone()
                    + ")<br>Goal: " + (goal == null ? "none" : goal.getGoalType() + " to " + goal.getTargetValue()
                    + " by " + goal.getTargetDate()) + "<br>Current trainer: "
                    + (current == null ? "none" : current.getName()) + "</html>");
            view.setEnabled(true);
            trainerRows.setRowCount(0);
            check.setText(" ");
        }));
        keyword.addActionListener(e -> search.doClick());
        view.addActionListener(e -> Dialogs.attempt(this, () -> {
            trainers.clear();
            trainers.addAll(controller.viewTrainers(member.getUserId())); // steps 3-4
            trainerRows.setRowCount(0);
            for (Trainer t : trainers) {
                trainerRows.addRow(new Object[]{t.getName(), t.getSpecialty(), t.getMemberCount() + " / " + t.getMaxMembers(),
                        controller.isPresentToday(t) ? "Yes" : "No"});
            }
            select.setEnabled(true);
        }));
        select.addActionListener(e -> Dialogs.attempt(this, () -> {
            if (table.getSelectedRow() < 0) {
                Dialogs.error(this, "Select a trainer in the table.");
                return;
            }
            Trainer t = trainers.get(table.getSelectedRow());
            boolean ok = controller.selectTrainer(t.getUserId()); // steps 5-6
            String others = controller.getAlternatives().stream().map(User::getName).collect(Collectors.joining(", "));
            refusedBefore |= !ok;
            check.setText(ok ? t.getName() + " has room and is present today."
                    + (refusedBefore ? " As a substitute, write the reason below." : "")
                    : "<html><b>Warning:</b> " + t.getName() + " is not present today or has no room. Available instead: "
                    + (others.isEmpty() ? "none" : others) + ".<br>Pick a substitute (or keep " + t.getName()
                    + ") and write the reason below; it is recorded.</html>");
            confirm.setEnabled(true);
        }));
        confirm.addActionListener(e -> Dialogs.attempt(this, () -> {
            Trainer t = trainers.get(Math.max(0, table.getSelectedRow()));
            controller.setSubstituteReason(reason.getText());
            TrainerAssignment a = controller.confirmAssignment(member.getUserId(), t.getUserId(),
                    Form.date(start, "the start date"), Form.optionalDate(end, "the end date")); // steps 7-9
            confirm.setEnabled(false);
            Dialogs.info(this, member.getName() + " is now assigned to " + a.getTrainer().getName()
                    + ". Both have been notified.");
        }));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        searchRow.add(keyword);
        searchRow.add(search);
        add(Form.title("Assign Trainer to Member"), BorderLayout.NORTH);
        add(new Form().add("Member (name, ID or phone)", searchRow).row(profile).row(view)
                .row(AdminHome.scroll(table, 520, 110)).row(select).row(check)
                .add("Start date", start).add("End date (blank = permanent)", end).add("Reason (substitute)", reason)
                .row(confirm), BorderLayout.CENTER);
    }
}
