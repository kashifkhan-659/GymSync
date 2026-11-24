package com.gymsync.ui.admin;

import com.gymsync.bl.controller.ReportController;
import com.gymsync.bl.domain.MembershipPlan;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.domain.report.Report;
import com.gymsync.ui.BarChartPanel;
import com.gymsync.ui.Dialogs;
import com.gymsync.ui.Form;
import com.gymsync.ui.Format;
import com.gymsync.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * UC-11 screen: report type, filters, then a table, totals and one bar chart; export to CSV or TXT.
 */
public class ReportsScreen extends JPanel {

    private final DefaultTableModel table = new DefaultTableModel();
    private final JLabel totals = new JLabel(" ");
    private final BarChartPanel chart = new BarChartPanel("");

    public ReportsScreen(ReportController controller) {
        super(new BorderLayout());
        List<MembershipPlan> plans = controller.getPlans();
        List<Trainer> trainers = controller.getTrainers();
        JComboBox<String> type = new JComboBox<>(controller.selectReports().toArray(String[]::new)); // steps 1-2
        JButton choose = new JButton("Choose");
        JTextField start = new JTextField(LocalDate.now().minusDays(30).toString(), 10);
        JTextField end = new JTextField(LocalDate.now().toString(), 10);
        JComboBox<String> plan = new JComboBox<>();
        plan.addItem("All plans");
        plans.forEach(p -> plan.addItem(p.getPlanName()));
        JComboBox<String> trainer = new JComboBox<>();
        trainer.addItem("All trainers");
        trainers.forEach(t -> trainer.addItem(t.getName()));
        JComboBox<String> group = new JComboBox<>(ReportController.MEMBER_GROUPS.toArray(String[]::new));
        JButton generate = Theme.primary(new JButton("Generate report"));
        JComboBox<String> format = new JComboBox<>(ReportController.FORMATS.toArray(String[]::new));
        JButton export = new JButton("Export");
        List<JComponent> filters = List.of(start, end, plan, trainer, group, generate);
        filters.forEach(c -> c.setEnabled(false));
        export.setEnabled(false);
        chart.setBorder(BorderFactory.createTitledBorder("Chart"));

        choose.addActionListener(e -> Dialogs.attempt(this, () -> {
            controller.selectReportType(type.getItemAt(type.getSelectedIndex())); // steps 3-4
            filters.forEach(c -> c.setEnabled(true));
            export.setEnabled(false);
        }));
        generate.addActionListener(e -> Dialogs.attempt(this, () -> {
            int planIndex = plan.getSelectedIndex();
            int trainerIndex = trainer.getSelectedIndex();
            Report r = controller.generateReport(Form.date(start, "the start date"), Form.date(end, "the end date"),
                    planIndex == 0 ? 0 : plans.get(planIndex - 1).getPlanId(),
                    trainerIndex == 0 ? 0 : trainers.get(trainerIndex - 1).getUserId(),
                    group.getItemAt(group.getSelectedIndex())); // steps 5-6
            table.setDataVector(r.getRows().stream().map(List::toArray).toArray(Object[][]::new), r.getColumns().toArray());
            totals.setText(r.getRows().isEmpty() ? "No data matches these filters." // 6b
                    : r.getTotals().entrySet().stream().map(t -> t.getKey() + ": " + Format.number(t.getValue()))
                    .collect(Collectors.joining("   |   ")));
            chart.setBorder(BorderFactory.createTitledBorder(r.getReportType().replace('_', ' ').toLowerCase()));
            chart.setData(r.getChart());
            export.setEnabled(true);
        }));
        export.addActionListener(e -> Dialogs.attempt(this, () -> {
            File file = controller.exportReport(format.getItemAt(format.getSelectedIndex())); // steps 7-8
            Dialogs.info(this, "Saved to " + file.getAbsolutePath());
        }));

        JPanel typeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        typeRow.add(type);
        typeRow.add(choose);
        JPanel exportRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        exportRow.add(format);
        exportRow.add(export);
        add(Form.title("Generate Reports"), BorderLayout.NORTH);
        add(new Form().add("Report type", typeRow).add("From", start).add("To", end).add("Plan", plan)
                .add("Trainer", trainer).add("Member group", group).row(generate).row(totals)
                .row(AdminHome.scroll(AdminHome.table(table), 760, 180)).row(chart).add("Export as", exportRow),
                BorderLayout.CENTER);
    }
}
