package com.gymsync.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.ui.FlatUIUtils;
import com.gymsync.bl.controller.GymSyncException;
import com.gymsync.bl.controller.SessionController;
import com.gymsync.bl.domain.User;
import com.gymsync.ui.common.BackgroundPanel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.function.Consumer;

/**
 * Email + password login (precondition of UC-02 to UC-12) on a full-window gym photo. Enter in either
 * field logs in. "Register as new member" opens UC-01.
 */
public class LoginPanel extends BackgroundPanel {

    private static final Color CARD_GLASS = new Color(0x1A, 0x1A, 0x1D, 225); // SURFACE, slightly see-through
    private static final int ARC = 18;

    private final JTextField email = new JTextField(26);
    private final JPasswordField password = new JPasswordField(26);

    public LoginPanel(SessionController session, Consumer<User> onLogin, Runnable onRegister) {
        super("/images/gym-bg-1.jpg", new GridBagLayout());
        password.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        email.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "name@gymsync.pk");
        JButton login = Theme.primary(new JButton("Log in"));
        JButton register = new JButton("Register as new member");
        register.addActionListener(e -> onRegister.run());
        JCheckBox remember = new JCheckBox("Remember me"); // display only: stores and loads nothing
        remember.setOpaque(false);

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
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(24, 30, 26, 30));
        JLabel title = Form.title("Log in");
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0)); // aligned with the fields
        form.add(title);
        form.add(new JLabel("Email"));
        form.add(email);
        form.add(new JLabel("Password"));
        form.add(password);
        form.add(login);
        form.add(register);
        form.add(remember);

        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) { // rounded glass card with a red top edge
                FlatUIUtils.setRenderingHints(g);
                g.setColor(CARD_GLASS);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
                g.setColor(Theme.RED);
                g.fillRect(ARC / 2, 0, getWidth() - ARC, 4);
            }
        };
        card.setOpaque(false);
        card.add(form, BorderLayout.CENTER);

        JLabel tagline = new JLabel("TRAIN HARD.  TRACK EVERYTHING.", SwingConstants.CENTER);
        tagline.setForeground(Theme.TEXT_SECONDARY);
        tagline.setFont(tagline.getFont().deriveFont(Font.BOLD, 13f));
        JLabel mark = Theme.wordmark(46f);
        mark.setHorizontalAlignment(SwingConstants.CENTER);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        add(mark, c);
        c.insets.set(2, 0, 22, 0);
        add(tagline, c);
        c.insets.set(0, 0, 0, 0);
        add(card, c);
    }

    public void clear() {
        email.setText("");
        password.setText("");
    }
}
