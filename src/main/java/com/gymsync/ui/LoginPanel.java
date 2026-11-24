package com.gymsync.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.gymsync.bl.controller.GymSyncException;
import com.gymsync.bl.controller.SessionController;
import com.gymsync.bl.domain.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.function.Consumer;

/**
 * Email + password login (precondition of UC-02 to UC-12). Enter in either field logs in.
 * "Register as new member" opens UC-01.
 */
public class LoginPanel extends JPanel {

    private final JTextField email = new JTextField(26);
    private final JPasswordField password = new JPasswordField(26);

    public LoginPanel(SessionController session, Consumer<User> onLogin, Runnable onRegister) {
        super(new GridBagLayout());
        setBackground(Theme.CONTENT_BACKGROUND);
        password.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        email.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "name@gymsync.pk");
        JButton login = Theme.primary(new JButton("Log in"));
        JButton register = new JButton("Register as new member");
        register.addActionListener(e -> onRegister.run());
        JCheckBox remember = new JCheckBox("Remember me"); // display only: stores and loads nothing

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
        email.addActionListener(e -> doLogin.run());
        password.addActionListener(e -> doLogin.run());

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
        form.setBorder(BorderFactory.createEmptyBorder(20, 28, 24, 28));
        JLabel title = Form.title("Log in");
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0)); // aligned with the fields
        form.add(title);
        form.add(new JLabel("Email"));
        form.add(email);
        form.add(new JLabel("Password"));
        form.add(password);
        form.add(login);
        form.add(register);
        form.add(remember);
        add(Theme.card(form));
    }

    public void clear() {
        email.setText("");
        password.setText("");
    }
}
