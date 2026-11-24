package com.gymsync.ui;

import com.gymsync.app.AppContext;
import com.gymsync.controller.SessionController;
import com.gymsync.domain.Admin;
import com.gymsync.domain.Member;
import com.gymsync.domain.Trainer;
import com.gymsync.domain.User;
import com.gymsync.ui.admin.AdminHome;
import com.gymsync.ui.common.InboxScreen;
import com.gymsync.ui.member.MemberHome;
import com.gymsync.ui.trainer.TrainerHome;

import javax.swing.JCheckBoxMenuItem;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.util.Map;
import java.util.function.Function;

/**
 * The one window: Login card, then the home of the logged-in role. Menu bar: Account (Inbox, Log out)
 * and Demo (simulate the two external systems being offline).
 */
public class MainFrame extends JFrame {

    private static final String LOGIN = "login";
    private static final String HOME = "home";

    /** Polymorphism at the UI boundary: getRole() picks the home screen from this map, no type checks. */
    private final Map<String, Function<User, JComponent>> homes = Map.of(
            Member.ROLE, MemberHome::new,
            Trainer.ROLE, TrainerHome::new,
            Admin.ROLE, AdminHome::new);

    private final SessionController session;
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final LoginPanel loginPanel;
    private final JMenu account = new JMenu("Account");
    private JComponent home;

    public MainFrame(AppContext context) {
        super("GymSync");
        session = context.newSessionController();
        loginPanel = new LoginPanel(session, this::showHome);
        root.add(loginPanel, LOGIN);
        setContentPane(root);
        setJMenuBar(menuBar());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
    }

    private void showHome(User user) {
        home = homes.get(user.getRole()).apply(user);
        root.add(home, HOME);
        cards.show(root, HOME);
        account.setEnabled(true);
        setTitle("GymSync - " + user.getName());
    }

    private void logout() {
        session.logout();
        root.remove(home);
        home = null;
        loginPanel.clear();
        cards.show(root, LOGIN);
        account.setEnabled(false);
        setTitle("GymSync");
    }

    private JMenuBar menuBar() {
        JMenuItem inbox = new JMenuItem("Inbox");
        inbox.addActionListener(e -> JOptionPane.showMessageDialog(this, new InboxScreen(session.getInbox()),
                "Inbox", JOptionPane.PLAIN_MESSAGE));
        JMenuItem logout = new JMenuItem("Log out");
        logout.addActionListener(e -> logout());
        account.add(inbox);
        account.add(logout);
        account.setEnabled(false);

        JCheckBoxMenuItem gatewayOffline = new JCheckBoxMenuItem("Payment gateway offline");
        gatewayOffline.addActionListener(e -> session.setPaymentGatewayOnline(!gatewayOffline.isSelected()));
        JCheckBoxMenuItem notificationsOffline = new JCheckBoxMenuItem("Notification service offline");
        notificationsOffline.addActionListener(e -> session.setNotificationsOnline(!notificationsOffline.isSelected()));
        JMenu demo = new JMenu("Demo");
        demo.add(gatewayOffline);
        demo.add(notificationsOffline);

        JMenuBar bar = new JMenuBar();
        bar.add(account);
        bar.add(demo);
        return bar;
    }
}
