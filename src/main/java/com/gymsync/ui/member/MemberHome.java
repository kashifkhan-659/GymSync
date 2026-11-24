package com.gymsync.ui.member;

import com.gymsync.app.AppContext;
import com.gymsync.controller.RegistrationController;
import com.gymsync.domain.Membership;
import com.gymsync.domain.Payment;
import com.gymsync.domain.User;
import com.gymsync.ui.Form;
import com.gymsync.ui.Format;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * Member home: sidebar of use cases + content area. Each button opens its screen with a new
 * controller (architecture §5.6). The dashboard is UC-01 step 10.
 */
public class MemberHome extends JPanel {

    private final AppContext context;
    private final JPanel content = new JPanel(new BorderLayout());

    public MemberHome(AppContext context, User member) {
        super(new BorderLayout());
        this.context = context;
        JPanel sidebar = new JPanel(new GridLayout(0, 1, 0, 6));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        sidebar.add(button("Dashboard", this::showDashboard));
        sidebar.add(button("Set Fitness Goal", this::showSetGoal));
        sidebar.add(button("Log Workout", () -> show(new LogWorkoutScreen(context.newWorkoutController()))));
        sidebar.add(button("Log Meals", () -> show(new LogMealScreen(context.newMealController()))));
        sidebar.add(button("My Progress", () -> show(new ProgressScreen(context.newProgressController(), this::showSetGoal))));
        JPanel west = new JPanel(new BorderLayout());
        west.add(sidebar, BorderLayout.NORTH);
        add(west, BorderLayout.WEST);

        JLabel welcome = new JLabel("Welcome, " + member.getName());
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 20f));
        welcome.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));
        add(welcome, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        showDashboard();
    }

    private void showSetGoal() {
        show(new SetGoalScreen(context.newGoalController()));
    }

    /** UC-01 step 10: receipt and status, or "Buy membership" when none is active. */
    private void showDashboard() {
        RegistrationController controller = context.newRegistrationController();
        Membership ms = controller.viewDashboard();
        Form dashboard = new Form();
        if (ms == null) {
            JButton buy = new JButton("Buy membership");
            buy.addActionListener(e -> show(new RegisterScreen(context.newRegistrationController(), false,
                    this::showDashboard, this::showDashboard)));
            dashboard.row(new JLabel("You have no active membership. Buy one to check in at the gym.")).row(buy);
        } else {
            dashboard.add("Plan", new JLabel(ms.getPlan().getPlanName()))
                    .add("Status", new JLabel(ms.getStatus()))
                    .add("Start date", new JLabel(Format.date(ms.getStartDate())))
                    .add("End date", new JLabel(Format.date(ms.getEndDate())));
            Payment p = ms.getLastPayment();
            if (p != null) {
                dashboard.add("Receipt", new JLabel(p.getTransactionId() + ", " + Format.money(p.getAmount()) + " by "
                        + p.getMethod() + " on " + Format.date(p.getPaymentDate())));
            }
        }
        JPanel page = new JPanel(new BorderLayout());
        page.add(Form.title("Dashboard"), BorderLayout.NORTH);
        page.add(dashboard, BorderLayout.CENTER);
        show(page);
    }

    private void show(JComponent screen) {
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(screen, BorderLayout.NORTH); // keep forms at their natural height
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
