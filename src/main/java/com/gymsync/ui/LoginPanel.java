package com.gymsync.ui;

import com.gymsync.controller.GymSyncException;
import com.gymsync.controller.SessionController;
import com.gymsync.domain.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.function.Consumer;

/**
 * Email + password login (precondition of UC-02 to UC-12). "Register as new member" opens UC-01 in Phase 4.
 */
public class LoginPanel extends JPanel {

    private final JTextField email = new JTextField(24);
    private final JPasswordField password = new JPasswordField(24);

    public LoginPanel(SessionController session, Consumer<User> onLogin) {
        super(new GridBagLayout());
        JLabel title = new JLabel("GymSync");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        JButton login = new JButton("Log in");
        JButton register = new JButton("Register as new member");
        register.setEnabled(false);
        register.setToolTipText("Coming with UC-01 (Phase 4)");

        Runnable doLogin = () -> {
            try {
                User user = session.login(email.getText(), new String(password.getPassword()));
                password.setText("");
                onLogin.accept(user);
            } catch (GymSyncException e) {
                Dialogs.error(this, e.getMessage());
            }
        };
        login.addActionListener(e -> doLogin.run());
        password.addActionListener(e -> doLogin.run());

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        form.add(title);
        form.add(new JLabel("Email"));
        form.add(email);
        form.add(new JLabel("Password"));
        form.add(password);
        form.add(login);
        form.add(register);
        add(form);
    }

    public void clear() {
        email.setText("");
        password.setText("");
    }
}
