package com.gymsync.ui.trainer;

import com.gymsync.bl.controller.FeedbackController;
import com.gymsync.bl.controller.GymSyncException;
import com.gymsync.bl.domain.Feedback;
import com.gymsync.bl.domain.FitnessGoal;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.ProgressSummary;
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
import javax.swing.JTextArea;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * UC-07 screen: assigned members (2a), recent activity and goal, topic + type, ready-made messages,
 * a message box with a 1000-character counter (8a), "Sent" with the time.
 */
public class SendFeedbackScreen extends JPanel {

    private final JLabel activity = new JLabel(" ");
    private final JTextArea message = new JTextArea(6, 50);
    private final JLabel counter = new JLabel("0 / " + Feedback.MAX_LENGTH);
    private final JLabel sent = new JLabel(" ");
    private final JPanel readyMade = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));

    public SendFeedbackScreen(FeedbackController controller) {
        super(new BorderLayout());
        add(Form.title("Send Feedback"), BorderLayout.NORTH);
        List<Member> members;
        try {
            members = controller.selectSendFeedback(); // steps 1-2
        } catch (GymSyncException e) { // 2a: the use case ends
            add(new Form().row(new JLabel(e.getMessage())), BorderLayout.CENTER);
            return;
        }

        JComboBox<String> memberBox = new JComboBox<>(members.stream().map(Member::getName).toArray(String[]::new));
        JComboBox<String> topic = new JComboBox<>(FeedbackController.TOPICS.toArray(String[]::new));
        JComboBox<String> type = new JComboBox<>(FeedbackController.TYPES.toArray(String[]::new));
        JButton select = new JButton("Select member");
        JButton write = new JButton("Write message");
        JButton submit = Theme.primary(new JButton("Send feedback"));
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        List<JComponent> writing = new ArrayList<>(List.of(topic, type, write));
        List<JComponent> sending = List.of(message, submit);
        writing.forEach(c -> c.setEnabled(false));
        sending.forEach(c -> c.setEnabled(false));
        message.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                count();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                count();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                count();
            }
        });

        select.addActionListener(e -> Dialogs.attempt(this, () -> {
            ProgressSummary week = controller.selectMember(members.get(memberBox.getSelectedIndex()).getUserId()); // 3-4
            FitnessGoal goal = controller.getGoal();
            activity.setText("<html>Last 7 days: " + Format.number(week.getWorkoutsPerWeek()) + " workout(s), volume "
                    + Format.number(week.getTrainingVolume()) + " kg, average " + Format.number(week.getAvgDailyCalories())
                    + " kcal a day<br>Goal: " + (goal == null ? "none" : goal.getGoalType() + " "
                    + Format.number(goal.getStartValue()) + " to " + Format.number(goal.getTargetValue())
                    + " by " + goal.getTargetDate()) + "</html>");
            writing.forEach(c -> c.setEnabled(true));
            sent.setText(" ");
        }));
        write.addActionListener(e -> Dialogs.attempt(this, () -> {
            controller.chooseFeedbackTopic(topic.getItemAt(topic.getSelectedIndex()),
                    type.getItemAt(type.getSelectedIndex())); // steps 5-6
            readyMade.removeAll();
            for (String text : controller.getReadyMadeMessages()) {
                JButton use = new JButton(text);
                use.addActionListener(ev -> message.setText(text));
                readyMade.add(use);
            }
            readyMade.revalidate();
            readyMade.repaint();
            sending.forEach(c -> c.setEnabled(true));
        }));
        submit.addActionListener(e -> Dialogs.attempt(this, () -> {
            sent.setText("Sent " + Format.dateTime(controller.submitFeedback(message.getText())) + "."); // steps 7-9
            sending.forEach(c -> c.setEnabled(false));
        }));

        add(new Form().add("Member", memberBox).row(select).row(activity).add("Topic", topic).add("Type", type)
                .row(write).row(new JLabel("Ready-made messages (click to use):")).row(readyMade)
                .row(new JScrollPane(message)).row(counter).row(submit).row(sent), BorderLayout.CENTER);
    }

    private void count() {
        int length = message.getText().length();
        counter.setText(length + " / " + Feedback.MAX_LENGTH + (length > Feedback.MAX_LENGTH ? "  (too long)" : ""));
    }
}
