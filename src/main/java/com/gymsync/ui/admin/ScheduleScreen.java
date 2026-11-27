package com.gymsync.ui.admin;

import com.gymsync.bl.controller.ScheduleController;
import com.gymsync.bl.domain.GymArea;
import com.gymsync.bl.domain.ScheduleEntry;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.ui.Dialogs;
import com.gymsync.ui.Form;
import com.gymsync.ui.Theme;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * UC-10 screen: the week as a grid (days x entries), previous/next week, cancel an entry (3a), and the
 * entry form with repeat (5a); clashes (6a) and trainers on leave (6b) are shown as errors.
 */
public class ScheduleScreen extends JPanel {

    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    private final DefaultTableModel grid = new DefaultTableModel(0, 7);
    private final JLabel weekLabel = new JLabel(" ");
    private final JLabel summary = new JLabel(" ");
    private final List<List<ScheduleEntry>> byDay = new ArrayList<>();
    private LocalDate monday = LocalDate.now().with(DayOfWeek.MONDAY);

    public ScheduleScreen(ScheduleController controller) {
        super(new BorderLayout());
        JTable table = AdminHome.table(grid);
        table.setCellSelectionEnabled(true);
        table.setRowHeight(62); // three short lines per entry
        grid.setColumnIdentifiers(DAYS);
        JButton previous = new JButton("< Previous week");
        JButton next = new JButton("Next week >");
        JButton cancel = Theme.danger(new JButton("Cancel selected entry"));
        previous.addActionListener(e -> showWeek(controller.viewWeek(monday = monday.minusWeeks(1))));
        next.addActionListener(e -> showWeek(controller.viewWeek(monday = monday.plusWeeks(1))));
        cancel.addActionListener(e -> Dialogs.attempt(this, () -> { // 3a
            int row = table.getSelectedRow();
            int col = table.getSelectedColumn();
            if (row < 0 || col < 0 || row >= byDay.get(col).size()) {
                Dialogs.error(this, "Select an entry in the timetable first.");
                return;
            }
            controller.cancelEntry(byDay.get(col).get(row).getEntryId());
            showWeek(controller.viewWeek(monday));
        }));

        List<Trainer> trainers = controller.getTrainers();
        List<GymArea> areas = controller.getAreas();
        JComboBox<String> type = new JComboBox<>(ScheduleController.ENTRY_TYPES.toArray(String[]::new));
        JComboBox<String> trainerBox = new JComboBox<>();
        trainerBox.addItem("(no trainer)");
        trainers.forEach(t -> trainerBox.addItem(t.getName() + " (" + t.getStatus() + ")"));
        JComboBox<String> areaBox = new JComboBox<>(areas.stream().map(a -> a.getAreaName() + " (max " + a.getCapacity() + ")")
                .toArray(String[]::new));
        JTextField date = new JTextField(LocalDate.now().plusDays(1).toString(), 10);
        JTextField start = new JTextField("18:00", 5);
        JTextField end = new JTextField("19:00", 5);
        JTextField capacity = new JTextField("15", 4);
        JComboBox<String> repeat = new JComboBox<>(ScheduleController.REPEATS.toArray(String[]::new));
        JButton add = new JButton("Add entry");
        JButton submit = new JButton("Check entry");
        JButton confirm = Theme.primary(new JButton("Confirm change"));
        List<JComponent> form = List.of(type, trainerBox, areaBox, date, start, end, capacity, repeat, submit);
        form.forEach(c -> c.setEnabled(false));
        confirm.setEnabled(false);

        add.addActionListener(e -> {
            controller.selectAddEntry(); // steps 3-4
            form.forEach(c -> c.setEnabled(true));
            summary.setText(" ");
        });
        submit.addActionListener(e -> {
            confirm.setEnabled(false);
            Dialogs.attempt(this, () -> {
                int trainerIndex = trainerBox.getSelectedIndex();
                List<ScheduleEntry> entries = controller.submitEntry(type.getItemAt(type.getSelectedIndex()),
                        trainerIndex == 0 ? 0 : trainers.get(trainerIndex - 1).getUserId(),
                        areas.get(areaBox.getSelectedIndex()).getAreaId(), Form.date(date, "the date"),
                        Form.time(start, "the start time"), Form.time(end, "the end time"),
                        Form.whole(capacity, "the capacity"), repeat.getItemAt(repeat.getSelectedIndex())); // steps 5-6
                summary.setText("No clashes. " + entries.size() + " entr" + (entries.size() == 1 ? "y" : "ies") + " on "
                        + entries.stream().map(x -> x.getDate().toString()).collect(Collectors.joining(", "))
                        + ". Confirm to add.");
                confirm.setEnabled(true);
            });
        });
        confirm.addActionListener(e -> Dialogs.attempt(this, () -> {
            controller.confirmChange(); // steps 7-9
            confirm.setEnabled(false);
            form.forEach(c -> c.setEnabled(false));
            summary.setText("Added to the timetable.");
            showWeek(controller.viewWeek(monday));
        }));

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        nav.add(previous);
        nav.add(weekLabel);
        nav.add(next);
        nav.add(cancel);
        add(Form.title("Manage Schedules"), BorderLayout.NORTH);
        add(new Form().row(nav).row(AdminHome.scroll(table, 760, 260)).row(add).add("Type", type).add("Trainer", trainerBox)
                .add("Area", areaBox).add("Date", date).add("Start (HH:mm)", start).add("End (HH:mm)", end)
                .add("Capacity", capacity).add("Repeat", repeat).row(submit).row(summary).row(confirm), BorderLayout.CENTER);
        showWeek(controller.selectSchedules()); // steps 1-2
    }

    private void showWeek(List<ScheduleEntry> entries) {
        weekLabel.setText("Week of " + monday);
        byDay.clear();
        for (int d = 0; d < 7; d++) {
            byDay.add(new ArrayList<>());
        }
        entries.forEach(e -> byDay.get(e.getDate().getDayOfWeek().getValue() - 1).add(e));
        int rows = byDay.stream().mapToInt(List::size).max().orElse(0);
        grid.setRowCount(0);
        for (int r = 0; r < rows; r++) {
            Object[] row = new Object[7];
            for (int d = 0; d < 7; d++) {
                row[d] = r < byDay.get(d).size() ? cell(byDay.get(d).get(r)) : "";
            }
            grid.addRow(row);
        }
    }

    private static String cell(ScheduleEntry e) {
        boolean cancelled = ScheduleEntry.CANCELLED.equals(e.getStatus());
        return "<html>" + (cancelled ? "<s>" : "") + e.getStartTime() + "-" + e.getEndTime() + " " + e.getEntryType()
                + "<br>" + e.getArea().getAreaName() + (e.getLeader() == null ? "" : ", " + e.getLeader().getName())
                + (cancelled ? "</s> (cancelled)" : "") + "</html>";
    }
}
