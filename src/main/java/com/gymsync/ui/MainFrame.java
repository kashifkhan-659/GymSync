package com.gymsync.ui;

import com.gymsync.app.AppContext;
import com.gymsync.bl.controller.SessionController;
import com.gymsync.bl.domain.Admin;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.domain.User;
import com.gymsync.ui.admin.AdminHome;
import com.gymsync.ui.common.BackgroundPanel;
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
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.Map;
import java.util.function.Function;

/**
 * The one window: the Login screen, or a photo header band (wordmark, greeting, role badge) over the
 * role's home. Menu bar (its own row): Account (Inbox, Log out) and Demo (simulate the two external
 * systems offline; a strip at the bottom says so while one is off).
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
    private final JLabel greeting = new JLabel();
    private final JPanel badge = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final JLabel demoWarning = new JLabel();
    private final JPanel header = new BackgroundPanel("/images/gym-bg-2.jpg", new GridBagLayout());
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
        page.setBackground(Theme.BACKGROUND);
        buildHeader();
        page.add(header, BorderLayout.NORTH);
        page.add(root, BorderLayout.CENTER);
        page.add(demoStrip(), BorderLayout.SOUTH);
        setContentPane(page);
        setJMenuBar(menuBar());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(960, 600));
        setLocationRelativeTo(null);
    }

    /** Photo band shown after login: wordmark, "Welcome back, name" and the role badge. */
    private void buildHeader() {
        header.setPreferredSize(new Dimension(0, 150));
        header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.RED),
                BorderFactory.createEmptyBorder(16, 28, 16, 28)));
        greeting.setForeground(Theme.TEXT);
        greeting.setFont(greeting.getFont().deriveFont(Font.BOLD, 24f));
        badge.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.anchor = GridBagConstraints.WEST;
        header.add(Theme.wordmark(18f), c);
        c.insets.set(6, 0, 8, 0);
        header.add(greeting, c);
        c.insets.set(0, 0, 0, 0);
        header.add(badge, c);
        header.setVisible(false);
    }

    /** A visible reminder at the bottom while a simulated system is switched off (also on the login screen). */
    private JPanel demoStrip() {
        JPanel strip = new JPanel(new BorderLayout());
        strip.setBackground(Theme.BACKGROUND);
        strip.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.AMBER),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        demoWarning.setForeground(Theme.AMBER);
        demoWarning.setFont(demoWarning.getFont().deriveFont(Font.BOLD));
        strip.add(demoWarning, BorderLayout.WEST);
        strip.setVisible(false);
        demoWarning.addPropertyChangeListener("text", e -> strip.setVisible(!demoWarning.getText().isEmpty()));
        return strip;
    }

    private void showHome(User user) {
        home = homes.get(user.getRole()).apply(user);
        root.add(home, HOME);
        cards.show(root, HOME);
        account.setEnabled(true);
        greeting.setText("Welcome back, " + user.getName());
        badge.removeAll();
        badge.add(Theme.pill(user.getRole(), Theme.RED, false));
        header.setVisible(true);
        setTitle("GymSync - " + user.getName());
    }

    /** UC-01 from the login screen. Done (or leaving after the account was created) opens the member's home. */
    private void showRegister() {
        JPanel holder = new JPanel(new BorderLayout());
        holder.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        holder.setBackground(Theme.BACKGROUND);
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
        header.setVisible(false);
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
