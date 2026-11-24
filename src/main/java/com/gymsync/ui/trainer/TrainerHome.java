package com.gymsync.ui.trainer;

import com.gymsync.app.AppContext;
import com.gymsync.bl.controller.ProgressController;
import com.gymsync.bl.domain.Member;
import com.gymsync.ui.Dialogs;
import com.gymsync.ui.Form;
import com.gymsync.ui.HomeScreen;
import com.gymsync.ui.Theme;
import com.gymsync.ui.member.ProgressScreen;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import java.awt.BorderLayout;
import java.util.List;

/**
 * Trainer home: Assign Plan (UC-06), Send Feedback (UC-07), Member Progress (UC-05 1a).
 * Each button opens its screen with a new controller (architecture §5.6).
 */
public class TrainerHome extends HomeScreen {

    private final AppContext context;
    private final JToggleButton[] tasks = new JToggleButton[3];

    public TrainerHome(AppContext context) {
        this.context = context;
        tasks[0] = addTask("Assign Plan", () -> show(tasks[0], new AssignPlanScreen(context.newPlanController())));
        tasks[1] = addTask("Send Feedback", () -> show(tasks[1], new SendFeedbackScreen(context.newFeedbackController())));
        tasks[2] = addTask("Member Progress", this::showProgressPicker);
        show(null, Form.title("Choose a task on the left."));
    }

    /** UC-05 1a: the trainer first picks one of the assigned members. */
    private void showProgressPicker() {
        ProgressController controller = context.newTrainerProgressController();
        List<Member> members = controller.getAssignedMembers();
        JComboBox<String> box = new JComboBox<>(members.stream().map(Member::getName).toArray(String[]::new));
        JButton open = Theme.primary(new JButton("Open progress"));
        open.setEnabled(!members.isEmpty());
        open.addActionListener(e -> Dialogs.attempt(this, () -> {
            controller.selectMemberProgress(members.get(box.getSelectedIndex()).getUserId());
            show(tasks[2], new ProgressScreen(controller, null));
        }));
        JPanel page = new JPanel(new BorderLayout());
        page.add(Form.title("Member Progress"), BorderLayout.NORTH);
        page.add(members.isEmpty() ? new Form().row(new JLabel("You have no assigned members yet."))
                : new Form().add("Member", box).row(open), BorderLayout.CENTER);
        show(tasks[2], page);
    }
}
