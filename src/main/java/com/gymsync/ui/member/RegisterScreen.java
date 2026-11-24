package com.gymsync.ui.member;

import com.formdev.flatlaf.FlatClientProperties;
import com.gymsync.bl.controller.RegistrationController;
import com.gymsync.bl.domain.MembershipPlan;
import com.gymsync.bl.domain.Payment;
import com.gymsync.ui.Dialogs;
import com.gymsync.ui.Form;
import com.gymsync.ui.Format;
import com.gymsync.ui.Theme;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.util.List;

/**
 * UC-01 screen. A new user: registration form, then plan and payment. A logged-in member without an
 * active membership starts at the plan step (opened from the dashboard).
 */
public class RegisterScreen extends JPanel {

    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);
    private final RegistrationController controller;
    private final JLabel planDetails = new JLabel(" ");
    private final JComboBox<String> methods = new JComboBox<>();
    private final JComboBox<String> planBox = new JComboBox<>();
    private List<MembershipPlan> plans = List.of();

    public RegisterScreen(RegistrationController controller, boolean newUser, Runnable onDone, Runnable onCancel) {
        super(new BorderLayout());
        this.controller = controller;
        body.add(formStep(), "form");
        body.add(planStep(onDone), "plan");
        add(Form.title(newUser ? "Register and buy a membership" : "Buy a membership"), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        JButton cancel = new JButton(newUser ? "Back to login" : "Back to dashboard");
        cancel.addActionListener(e -> onCancel.run());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        south.add(cancel);
        add(south, BorderLayout.SOUTH);

        if (newUser) {
            controller.selectRegister(); // steps 1-2
            cards.show(body, "form");
        } else {
            showPlans();
        }
    }

    private JPanel formStep() {
        JTextField name = new JTextField(24);
        JTextField email = new JTextField(24);
        JTextField phone = new JTextField(24);
        JTextField dateOfBirth = new JTextField("2000-01-01", 10);
        JPasswordField password = new JPasswordField(24);
        password.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        JButton submit = Theme.primary(new JButton("Create account"));
        Form form = new Form()
                .add("Name", name).add("Email", email).add("Phone", phone)
                .add("Date of birth", dateOfBirth).add("Password", password)
                .row(new JLabel("At least 8 characters, with a letter and a digit."))
                .row(submit);
        submit.addActionListener(e -> Dialogs.attempt(this, () -> {
            controller.submitRegistration(name.getText(), email.getText(), phone.getText(),
                    Form.date(dateOfBirth, "the date of birth"), new String(password.getPassword())); // steps 3-4
            showPlans();
        }));
        return form;
    }

    private JPanel planStep(Runnable onDone) {
        JButton pay = Theme.primary(new JButton("Confirm payment"));
        controller.getPaymentMethods().forEach(methods::addItem);
        planBox.addActionListener(e -> selectPlan());
        pay.addActionListener(e -> Dialogs.attempt(this, () -> {
            MembershipPlan plan = plans.get(planBox.getSelectedIndex());
            Payment p = controller.confirmPayment(plan.getPlanId(), methods.getItemAt(methods.getSelectedIndex())); // steps 7-9
            Dialogs.info(this, "Payment approved. Receipt " + p.getTransactionId() + " for " + Format.money(p.getAmount())
                    + ".\nYour " + plan.getPlanName() + " membership is now active.");
            onDone.run();
        }));
        return new Form().add("Plan", planBox).row(planDetails).add("Payment method", methods).row(pay);
    }

    private void showPlans() {
        plans = controller.getPlanList();
        planBox.removeAllItems();
        plans.forEach(p -> planBox.addItem(p.getPlanName()));
        cards.show(body, "plan");
    }

    private void selectPlan() {
        if (planBox.getSelectedIndex() < 0) {
            return;
        }
        Dialogs.attempt(this, () -> {
            MembershipPlan plan = controller.selectPlan(plans.get(planBox.getSelectedIndex()).getPlanId()); // steps 5-6
            planDetails.setText(plan.getPlanName() + ": " + plan.getDurationMonths() + " month(s). Total "
                    + Format.money(controller.getTotal()) + ".");
        });
    }
}
