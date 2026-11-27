package com.gymsync.ui.member;

import com.gymsync.app.AppContext;
import com.gymsync.bl.controller.RegistrationController;
import com.gymsync.bl.domain.Membership;
import com.gymsync.bl.domain.Payment;
import com.gymsync.ui.Form;
import com.gymsync.ui.Format;
import com.gymsync.ui.HomeScreen;
import com.gymsync.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Member home: Dashboard (UC-01 step 10), Set Fitness Goal, Log Workout, Log Meals, My Progress.
 * Each button opens its screen with a new controller (architecture §5.6).
 */
public class MemberHome extends HomeScreen {

    private static final int TILE_GAP = 12;
    private static final int MIN_TILE_WIDTH = 200;
    private static final int MIN_TILE_HEIGHT = 100;

    private final AppContext context;
    private JToggleButton dashboard;
    private JToggleButton setGoal;

    public MemberHome(AppContext context) {
        this.context = context;
        dashboard = addTask("Dashboard", this::showDashboard);
        setGoal = addTask("Set Fitness Goal", this::showSetGoal);
        JToggleButton[] other = new JToggleButton[3];
        other[0] = addTask("Log Workout", () -> show(other[0], new LogWorkoutScreen(context.newWorkoutController())));
        other[1] = addTask("Log Meals", () -> show(other[1], new LogMealScreen(context.newMealController())));
        other[2] = addTask("My Progress",
                () -> show(other[2], new ProgressScreen(context.newProgressController(), this::showSetGoal)));
        showDashboard();
    }

    private void showSetGoal() {
        show(setGoal, new SetGoalScreen(context.newGoalController()));
    }

    /** UC-01 step 10: receipt and status, or "Buy membership" when none is active. */
    private void showDashboard() {
        RegistrationController controller = context.newRegistrationController();
        Membership ms = controller.viewDashboard();
        JPanel page = new JPanel(new BorderLayout());
        page.add(Form.title("Dashboard"), BorderLayout.NORTH);
        if (ms == null) {
            JButton buy = Theme.primary(new JButton("Buy membership"));
            buy.addActionListener(e -> show(dashboard, new RegisterScreen(context.newRegistrationController(), false,
                    this::showDashboard, this::showDashboard)));
            page.add(new Form().row(new JLabel("You have no active membership. Buy one to check in at the gym.")).row(buy),
                    BorderLayout.CENTER);
            show(dashboard, page);
            return;
        }
        List<JPanel> tiles = new ArrayList<>();
        tiles.add(Theme.statCard("Plan", Theme.big(ms.getPlan().getPlanName()), null));
        JPanel status = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 6));
        status.setOpaque(false);
        status.add(Theme.statusPill(ms.getStatus()));
        tiles.add(Theme.statCard("Status", status, null));
        tiles.add(Theme.statCard("Start", Theme.big(Format.date(ms.getStartDate())), null));
        tiles.add(Theme.statCard("End", Theme.big(Format.date(ms.getEndDate())), null));
        Payment p = ms.getLastPayment();
        if (p != null) {
            tiles.add(Theme.statCard("Receipt", Theme.big(Format.money(p.getAmount())),
                    p.getTransactionId() + ", " + p.getMethod() + ", " + Format.date(p.getPaymentDate())));
        }
        page.add(tileGrid(tiles), BorderLayout.CENTER);
        showFull(dashboard, page);
    }

    /**
     * Tiles that fill the area in both directions. On every resize the column count is picked so tiles
     * come out closest to a 16:10 card shape and stay readable: wide window = one row, tall or narrow =
     * more rows. A shorter last row stretches its tiles, so there is never an empty hole.
     */
    private static JPanel tileGrid(List<JPanel> tiles) {
        JPanel grid = new JPanel();
        grid.setOpaque(false);
        grid.setBorder(BorderFactory.createEmptyBorder(8, 20, 20, 20));
        int[] shown = {0}; // columns currently laid out; rebuild only when that changes
        grid.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int cols = bestColumns(tiles.size(), grid.getWidth() - 40, grid.getHeight() - 28);
                if (cols == shown[0]) {
                    return;
                }
                shown[0] = cols;
                int rows = (tiles.size() + cols - 1) / cols;
                grid.removeAll();
                grid.setLayout(new GridLayout(rows, 1, 0, TILE_GAP));
                for (int r = 0; r < rows; r++) {
                    JPanel row = new JPanel(new GridLayout(1, 0, TILE_GAP, 0));
                    row.setOpaque(false);
                    tiles.subList(r * cols, Math.min(tiles.size(), (r + 1) * cols)).forEach(row::add);
                    grid.add(row);
                }
                grid.revalidate();
                grid.repaint();
            }
        });
        return grid;
    }

    private static int bestColumns(int n, int width, int height) {
        int best = 1;
        double bestScore = Double.MAX_VALUE;
        for (int cols = 1; cols <= n; cols++) {
            int rows = (n + cols - 1) / cols;
            double w = (width - (cols - 1) * TILE_GAP) / (double) cols;
            double h = (height - (rows - 1) * TILE_GAP) / (double) rows;
            double score = Math.abs(Math.log(Math.max(w, 1) / Math.max(h, 1) / 1.6))
                    + (w < MIN_TILE_WIDTH || h < MIN_TILE_HEIGHT ? 10 : 0); // too small to read: last resort
            if (score < bestScore) {
                bestScore = score;
                best = cols;
            }
        }
        return best;
    }
}
