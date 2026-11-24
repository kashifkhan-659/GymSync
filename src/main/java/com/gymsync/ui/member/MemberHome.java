package com.gymsync.ui.member;

import com.gymsync.app.AppContext;
import com.gymsync.bl.controller.RegistrationController;
import com.gymsync.bl.domain.Membership;
import com.gymsync.bl.domain.Payment;
import com.gymsync.ui.Form;
import com.gymsync.ui.Format;
import com.gymsync.ui.HomeScreen;
import com.gymsync.ui.Theme;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import java.awt.BorderLayout;

/**
 * Member home: Dashboard (UC-01 step 10), Set Fitness Goal, Log Workout, Log Meals, My Progress.
 * Each button opens its screen with a new controller (architecture §5.6).
 */
public class MemberHome extends HomeScreen {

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
        Form card = new Form();
        if (ms == null) {
            JButton buy = Theme.primary(new JButton("Buy membership"));
            buy.addActionListener(e -> show(dashboard, new RegisterScreen(context.newRegistrationController(), false,
                    this::showDashboard, this::showDashboard)));
            card.row(new JLabel("You have no active membership. Buy one to check in at the gym.")).row(buy);
        } else {
            card.add("Plan", new JLabel(ms.getPlan().getPlanName()))
                    .add("Status", new JLabel(ms.getStatus()))
                    .add("Start date", new JLabel(Format.date(ms.getStartDate())))
                    .add("End date", new JLabel(Format.date(ms.getEndDate())));
            Payment p = ms.getLastPayment();
            if (p != null) {
                card.add("Receipt", new JLabel(p.getTransactionId() + ", " + Format.money(p.getAmount()) + " by "
                        + p.getMethod() + " on " + Format.date(p.getPaymentDate())));
            }
        }
        JPanel page = new JPanel(new BorderLayout());
        page.add(Form.title("Dashboard"), BorderLayout.NORTH);
        page.add(card, BorderLayout.CENTER);
        show(dashboard, page);
    }
}
