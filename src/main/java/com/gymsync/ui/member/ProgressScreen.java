package com.gymsync.ui.member;

import com.gymsync.bl.controller.ProgressController;
import com.gymsync.bl.domain.FitnessGoal;
import com.gymsync.bl.domain.ProgressSummary;
import com.gymsync.ui.BarChartPanel;
import com.gymsync.ui.Dialogs;
import com.gymsync.ui.Form;
import com.gymsync.ui.Format;
import com.gymsync.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * UC-05 screen: date range (last 30 days), totals, four bar charts (click one for its records),
 * goal progress or a link to Set Fitness Goal (6a), and "Record weight". Also used by the trainer (Phase 5).
 */
public class ProgressScreen extends JPanel {

    private final ProgressController controller;
    private final Runnable onSetGoal;
    private final JTextField from = new JTextField(LocalDate.now().minusDays(ProgressController.DEFAULT_DAYS).toString(), 10);
    private final JTextField to = new JTextField(LocalDate.now().toString(), 10);
    private final JLabel totals = new JLabel(" ");
    private final JLabel goal = new JLabel(" ");
    private final JButton setGoal = new JButton("Set Fitness Goal");
    private final JButton visits = new JButton("Visits");
    private final Map<String, BarChartPanel> charts = new LinkedHashMap<>();

    /** onSetGoal: opens UC-02 (6a link); null = trainer view (no link, no "Record weight"). */
    public ProgressScreen(ProgressController controller, Runnable onSetGoal) {
        super(new BorderLayout());
        this.controller = controller;
        this.onSetGoal = onSetGoal;
        controller.selectMyProgress(); // steps 1-2

        JButton show = Theme.primary(new JButton("Show"));
        show.addActionListener(e -> showRange());
        JTextField weight = new JTextField(6);
        JButton record = new JButton("Record weight (kg)");
        record.addActionListener(e -> Dialogs.attempt(this, () -> {
            controller.recordWeight(Form.number(weight, "your weight"));
            weight.setText("");
            showRange();
        }));
        setGoal.setVisible(false);
        if (onSetGoal != null) {
            setGoal.addActionListener(e -> onSetGoal.run());
        }
        visits.addActionListener(e -> showRecords(ProgressSummary.VISITS));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("From"));
        top.add(from);
        top.add(new JLabel("to"));
        top.add(to);
        top.add(show);
        if (onSetGoal != null) { // member's own view only
            top.add(weight);
            top.add(record);
        }

        JPanel grid = new JPanel(new GridLayout(2, 2, 8, 8));
        chart(grid, ProgressSummary.WORKOUTS, "Workouts per week", new BarChartPanel("workouts"));
        chart(grid, ProgressSummary.VOLUME, "Training volume per week", new BarChartPanel("kg"));
        chart(grid, ProgressSummary.CALORIES, "Calories per day", new BarChartPanel("kcal"));
        chart(grid, ProgressSummary.WEIGHT, "Body weight", new BarChartPanel("kg", true));

        JPanel summary = new JPanel(new GridLayout(0, 1));
        summary.add(totals);
        JPanel goalRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        goalRow.add(goal);
        goalRow.add(setGoal);
        summary.add(goalRow);
        JPanel visitRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        visitRow.add(visits);
        summary.add(visitRow);

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.add(summary, BorderLayout.NORTH);
        center.add(grid, BorderLayout.CENTER);
        add(Form.title("Progress - " + controller.getMember().getName()), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout());
        body.add(top, BorderLayout.NORTH);
        body.add(center, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        showRange();
    }

    private void chart(JPanel grid, String chartId, String title, BarChartPanel chart) {
        chart.setPreferredSize(new Dimension(360, 180));
        chart.setBorder(BorderFactory.createTitledBorder(title + " (click for details)"));
        chart.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chart.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showRecords(chartId);
            }
        });
        charts.put(chartId, chart);
        grid.add(chart);
    }

    private void showRange() {
        Dialogs.attempt(this, () -> {
            ProgressSummary s = controller.selectDateRange(Form.date(from, "the start date"),
                    Form.date(to, "the end date")); // steps 3-4
            totals.setText("Workouts per week " + Format.number(s.getWorkoutsPerWeek())
                    + "   |   Training volume " + Format.number(s.getTrainingVolume()) + " kg"
                    + "   |   Average daily calories " + Format.number(s.getAvgDailyCalories())
                    + "   |   Weight trend " + Format.number(s.getWeightTrend()) + " kg");
            visits.setText("Visits: " + s.getVisitCount() + " (details)");
            charts.forEach((id, chart) -> chart.setData(s.getChartData(id)));
            showGoal();
        });
    }

    private void showGoal() {
        double percent = controller.viewGoalProgress(); // steps 5-6
        FitnessGoal g = controller.getGoal();
        setGoal.setVisible(g == null && onSetGoal != null);
        if (g == null) { // 6a
            goal.setText("No active goal: totals only.  ");
            return;
        }
        LocalDate finish = controller.getExpectedFinishDate();
        goal.setText("Goal " + g.getGoalType() + " (" + Format.number(g.getStartValue()) + " to "
                + Format.number(g.getTargetValue()) + " by " + Format.date(g.getTargetDate()) + "): "
                + Format.number(percent) + "% complete, " + Format.number(controller.getRemaining()) + " to go, "
                + (finish == null ? "not enough progress yet to estimate a finish date." : "expected finish " + finish + "."));
    }

    private void showRecords(String chartId) {
        Dialogs.attempt(this, () -> {
            JList<String> records = new JList<>(controller.selectChart(chartId).toArray(String[]::new)); // steps 7-8
            JScrollPane pane = new JScrollPane(records);
            pane.setPreferredSize(new Dimension(360, 240));
            JOptionPane.showMessageDialog(this, pane, "Records", JOptionPane.PLAIN_MESSAGE);
        });
    }
}
