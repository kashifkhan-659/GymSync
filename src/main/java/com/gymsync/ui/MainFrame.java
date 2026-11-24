package com.gymsync.ui;

import com.gymsync.app.AppContext;
import com.gymsync.bl.controller.SessionController;
import com.gymsync.bl.domain.Admin;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.domain.User;
import com.gymsync.ui.admin.AdminHome;
import com.gymsync.ui.common.InboxScreen;
import com.gymsync.ui.member.MemberHome;
import com.gymsync.ui.member.RegisterScreen;
import com.gymsync.ui.trainer.TrainerHome;

import javax.swing.BorderFactory;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.Map;
import java.util.function.Function;

/**
 * The one window: a header band (brand, user and role), then the Login card or the role's home.
 * Menu bar (its own row): Account (Inbox, Log out) and Demo (simulate the two external systems offline).
 */
public class MainFrame extends JFrame {

    private static final String LOGIN = "login";
    private static final String HOME = "home";
    private static final String REGISTER = "register";

    /** Polymorphism at the UI boundary: getRole() picks the home screen from this map, no type checks. */
    private final Map<String, Function<User, JComponent>> homes;

    private final AppContext context;
    private final SessionController session;
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final LoginPanel loginPanel;
    private final JMenu account = new JMenu("Account");
    private final JLabel who = new JLabel();
    private final JLabel demoWarning = new JLabel();
    private JComponent home;

    public MainFrame(AppContext context) {
        super("GymSync");
        this.context = context;
        homes = Map.of(
                Member.ROLE, user -> new MemberHome(context),
                Trainer.ROLE, user -> new TrainerHome(context),
                Admin.ROLE, user -> new AdminHome(context));
        session = context.newSessionController();
        loginPanel = new LoginPanel(session, this::showHome, this::showRegister);
        root.add(loginPanel, LOGIN);
        JPanel page = new JPanel(new BorderLayout());
        page.add(header(), BorderLayout.NORTH);
        page.add(root, BorderLayout.CENTER);
        setContentPane(page);
        setJMenuBar(menuBar());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 760);
        setLocationRelativeTo(null);
    }

    /** Dark accent band: "GymSync" on the left; the user, role and any offline Demo switch on the right. */
    private JPanel header() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        JLabel brand = new JLabel("GymSync");
        brand.setForeground(Color.WHITE);
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 22f));
        who.setForeground(Color.WHITE);
        who.setFont(who.getFont().deriveFont(Font.BOLD, 14f));
        demoWarning.setForeground(new Color(0xFFD36B));
        JPanel right = new JPanel(new BorderLayout(16, 0));
        right.setOpaque(false);
        right.add(demoWarning, BorderLayout.WEST);
        right.add(who, BorderLayout.EAST);
        header.add(brand, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private void showHome(User user) {
        home = homes.get(user.getRole()).apply(user);
        root.add(home, HOME);
        cards.show(root, HOME);
        account.setEnabled(true);
        String role = user.getRole().charAt(0) + user.getRole().substring(1).toLowerCase();
        who.setText(user.getName() + " - " + role);
        setTitle("GymSync - " + user.getName());
    }

    /** UC-01 from the login screen. Done (or leaving after the account was created) opens the member's home. */
    private void showRegister() {
        JPanel holder = new JPanel(new BorderLayout());
        holder.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        holder.setBackground(Theme.CONTENT_BACKGROUND);
        Runnable leave = () -> {
            root.remove(holder);
            User user = session.getCurrentUser();
            if (user == null) {
                cards.show(root, LOGIN);
            } else {
                showHome(user);
            }
        };
        JPanel form = new JPanel(new BorderLayout());
        form.add(new RegisterScreen(context.newRegistrationController(), true, leave, leave), BorderLayout.NORTH);
        holder.add(Theme.card(form), BorderLayout.CENTER);
        root.add(holder, REGISTER);
        cards.show(root, REGISTER);
    }

    private void logout() {
        session.logout();
        if (home != null) {
            root.remove(home);
        }
        home = null;
        loginPanel.clear();
        cards.show(root, LOGIN);
        account.setEnabled(false);
        who.setText("");
        setTitle("GymSync");
    }

    private void openInbox() {
        JDialog dialog = new JDialog(this, "Inbox", true);
        dialog.setContentPane(new InboxScreen(session.getInbox(), session::markRead));
        dialog.setSize(820, 540);
        dialog.setResizable(true);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private JMenuBar menuBar() {
        JMenuItem inbox = new JMenuItem("Inbox");
        inbox.addActionListener(e -> openInbox());
        JMenuItem logout = new JMenuItem("Log out");
        logout.addActionListener(e -> logout());
        account.add(inbox);
        account.add(logout);
        account.setEnabled(false);

        // the boxes show the adapters' real state, which is online at every start
        JCheckBoxMenuItem gatewayOffline = new JCheckBoxMenuItem("Payment gateway offline", !session.isPaymentGatewayOnline());
        JCheckBoxMenuItem notificationsOffline = new JCheckBoxMenuItem("Notification service offline",
                !session.isNotificationsOnline());
        gatewayOffline.addActionListener(e -> {
            session.setPaymentGatewayOnline(!gatewayOffline.isSelected());
            updateDemoWarning();
        });
        notificationsOffline.addActionListener(e -> {
            session.setNotificationsOnline(!notificationsOffline.isSelected()); // back online: FAILED ones are sent
            updateDemoWarning();
        });
        JMenu demo = new JMenu("Demo");
        demo.add(gatewayOffline);
        demo.add(notificationsOffline);

        JMenuBar bar = new JMenuBar();
        bar.add(account);
        bar.add(demo);
        return bar;
    }

    /** A visible reminder in the header while a simulated system is switched off. */
    private void updateDemoWarning() {
        String text = (session.isPaymentGatewayOnline() ? "" : "payments ")
                + (session.isNotificationsOnline() ? "" : "notifications ");
        demoWarning.setText(text.isEmpty() ? "" : "Demo: " + text.trim().replace(" ", " and ") + " offline");
    }
}
