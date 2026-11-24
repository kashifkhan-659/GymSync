package com.gymsync.ui.trainer;

import com.gymsync.app.AppContext;
import com.gymsync.controller.ProgressController;
import com.gymsync.domain.Member;
import com.gymsync.domain.User;
import com.gymsync.ui.Dialogs;
import com.gymsync.ui.Form;
import com.gymsync.ui.member.ProgressScreen;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

/**
 * Trainer home: Assign Plan (UC-06), Send Feedback (UC-07), Member Progress (UC-05 1a).
 * Each button opens its screen with a new controller (architecture §5.6).
 */
public class TrainerHome extends JPanel {

    private final AppContext context;
    private final JPanel content = new JPanel(new BorderLayout());

    public TrainerHome(AppContext context, User trainer) {
        super(new BorderLayout());
        this.context = context;
        JPanel sidebar = new JPanel(new GridLayout(0, 1, 0, 6));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        sidebar.add(button("Assign Plan", () -> show(new AssignPlanScreen(context.newPlanController()))));
        sidebar.add(button("Send Feedback", () -> show(new SendFeedbackScreen(context.newFeedbackController()))));
        sidebar.add(button("Member Progress", this::showProgressPicker));
        JPanel west = new JPanel(new BorderLayout());
        west.add(sidebar, BorderLayout.NORTH);
        add(west, BorderLayout.WEST);

        JLabel welcome = new JLabel("Welcome, " + trainer.getName());
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 20f));
        welcome.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));
        add(welcome, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        show(Form.title("Choose a task on the left."));
    }

    /** UC-05 1a: the trainer first picks one of the assigned members. */
    private void showProgressPicker() {
        ProgressController controller = context.newTrainerProgressController();
        List<Member> members = controller.getAssignedMembers();
        JComboBox<String> box = new JComboBox<>(members.stream().map(Member::getName).toArray(String[]::new));
        JButton open = new JButton("Open progress");
        open.setEnabled(!members.isEmpty());
        open.addActionListener(e -> Dialogs.attempt(this, () -> {
            controller.selectMemberProgress(members.get(box.getSelectedIndex()).getUserId());
            show(new ProgressScreen(controller, null));
        }));
        JPanel page = new JPanel(new BorderLayout());
        page.add(Form.title("Member Progress"), BorderLayout.NORTH);
        page.add(members.isEmpty() ? new Form().row(new JLabel("You have no assigned members yet."))
                : new Form().add("Member", box).row(open), BorderLayout.CENTER);
        show(page);
    }

    private void show(JComponent screen) {
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(screen, BorderLayout.NORTH);
        content.removeAll();
        content.add(new JScrollPane(holder), BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private static JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> action.run());
        return button;
    }
}
