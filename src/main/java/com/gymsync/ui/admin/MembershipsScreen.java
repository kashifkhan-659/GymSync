package com.gymsync.ui.admin;

import com.gymsync.bl.controller.MembershipController;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Membership;
import com.gymsync.bl.domain.MembershipPlan;
import com.gymsync.bl.domain.Payment;
import com.gymsync.bl.domain.Refund;
import com.gymsync.ui.Dialogs;
import com.gymsync.ui.Form;
import com.gymsync.ui.Format;
import com.gymsync.ui.Theme;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * UC-09 screen: members with status, search, a membership's plan, dates, payments and actions; the
 * action form with its rules; confirm (10a refund, 10b refused). "Membership plans" is 3a.
 */
public class MembershipsScreen extends JPanel {

    private final MembershipController controller;
    private final DefaultTableModel memberRows = new DefaultTableModel(new Object[]{"ID", "Member", "Phone", "Membership"}, 0);
    private final DefaultTableModel paymentRows =
            new DefaultTableModel(new Object[]{"Date", "Amount", "Method", "Status", "Transaction", "Refund"}, 0);
    private final DefaultTableModel planRows = new DefaultTableModel(new Object[]{"Plan", "Months", "Price"}, 0);
    private final List<Member> members = new ArrayList<>();
    private final List<Membership> memberships = new ArrayList<>();
    private final List<MembershipPlan> plans = new ArrayList<>();
    private final JComboBox<String> membershipBox = new JComboBox<>();
    private final JComboBox<String> actionBox = new JComboBox<>();
    private final JComboBox<String> newPlanBox = new JComboBox<>();
    private final JLabel details = new JLabel(" ");
    private final JLabel rules = new JLabel(" ");
    private Membership selected;

    public MembershipsScreen(MembershipController controller) {
        super(new BorderLayout());
        this.controller = controller;
        JTable memberTable = AdminHome.table(memberRows);
        JTextField keyword = new JTextField(16);
        JButton search = new JButton("Search");
        JButton open = new JButton("Open membership");
        JButton choose = new JButton("Choose action");
        JButton confirm = Theme.primary(new JButton("Confirm"));
        JTextField reason = new JTextField(30);
        JTextField start = new JTextField(LocalDate.now().toString(), 10);
        JTextField end = new JTextField(LocalDate.now().plusMonths(1).toString(), 10);

        showMembers(controller.selectMemberships()); // steps 1-2
        search.addActionListener(e -> showMembers(controller.searchMember(keyword.getText()))); // steps 3-4
        keyword.addActionListener(e -> search.doClick());
        memberTable.getSelectionModel().addListSelectionListener(e -> {
            int row = memberTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                memberships.clear();
                memberships.addAll(members.get(row).getMemberships());
                membershipBox.removeAllItems();
                memberships.forEach(ms -> membershipBox.addItem("#" + ms.getMembershipId() + " " + ms.getPlan().getPlanName()
                        + " " + ms.getStatus()));
            }
        });
        open.addActionListener(e -> {
            if (membershipBox.getSelectedIndex() >= 0) {
                openMembership(memberships.get(membershipBox.getSelectedIndex()).getMembershipId());
            }
        });
        choose.addActionListener(e -> Dialogs.attempt(this, () -> {
            String action = actionBox.getItemAt(actionBox.getSelectedIndex());
            rules.setText("<html>" + controller.selectAction(action) + "</html>"); // steps 7-8
            newPlanBox.setEnabled(Membership.CHANGE_PLAN.equals(action));
        }));
        confirm.addActionListener(e -> Dialogs.attempt(this, () -> {
            String action = actionBox.getItemAt(actionBox.getSelectedIndex());
            if (Membership.CHANGE_PLAN.equals(action) && newPlanBox.getSelectedIndex() >= 0) {
                controller.selectNewPlan(plans.get(newPlanBox.getSelectedIndex()).getPlanId());
            }
            controller.confirmAction(selected.getMembershipId(), action, reason.getText(),
                    Form.optionalDate(start, "the start date"), Form.optionalDate(end, "the end date")); // steps 9-11
            Refund refund = controller.getRefund();
            Dialogs.info(this, "Done. Status " + selected.getStatus() + ", ends " + Format.date(selected.getEndDate()) + "."
                    + (refund == null ? "" : "\nRefund " + Format.money(refund.getAmount()) + ": " + refund.getStatus() + "."));
            openMembership(selected.getMembershipId());
            showMembers(controller.searchMember(keyword.getText()));
        }));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        searchRow.add(keyword);
        searchRow.add(search);
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        actionRow.add(actionBox);
        actionRow.add(choose);
        newPlanBox.setEnabled(false);
        add(Form.title("Manage Memberships"), BorderLayout.NORTH);
        add(new Form().add("Search members", searchRow).row(AdminHome.scroll(memberTable, 560, 110))
                .add("Membership", membershipBox).row(open).row(details).row(AdminHome.scroll(AdminHome.table(paymentRows), 560, 90))
                .add("Action", actionRow).row(rules).add("New plan (change plan)", newPlanBox).add("Reason", reason)
                .add("Freeze from", start).add("Freeze until", end).row(confirm)
                .row(plansPanel()), BorderLayout.CENTER);
    }

    private void showMembers(List<Member> list) {
        members.clear();
        members.addAll(list);
        memberRows.setRowCount(0);
        for (Member m : list) {
            List<Membership> all = m.getMemberships();
            memberRows.addRow(new Object[]{m.getUserId(), m.getName(), m.getPhone(),
                    all.isEmpty() ? "none" : all.get(all.size() - 1).getStatus()});
        }
    }

    private void openMembership(int membershipId) {
        Dialogs.attempt(this, () -> {
            selected = controller.selectMembership(membershipId); // steps 5-6
            details.setText(selected.getPlan().getPlanName() + ": " + Format.date(selected.getStartDate()) + " to "
                    + Format.date(selected.getEndDate()) + ", status " + selected.getStatus()
                    + (selected.getFrozenUntil() == null ? "" : ", frozen until " + selected.getFrozenUntil()));
            paymentRows.setRowCount(0);
            for (Payment p : selected.getPaymentHistory()) {
                Refund r = p.getRefund();
                paymentRows.addRow(new Object[]{Format.date(p.getPaymentDate()), Format.money(p.getAmount()), p.getMethod(),
                        p.getStatus(), p.getTransactionId(), r == null ? "" : Format.money(r.getAmount()) + " " + r.getStatus()});
            }
            actionBox.removeAllItems();
            controller.getAvailableActions().forEach(actionBox::addItem);
            rules.setText(controller.getAvailableActions().isEmpty() ? "No actions are possible for this membership." : " ");
        });
    }

    /** 3a: add or remove membership plans. */
    private JPanel plansPanel() {
        JTable table = AdminHome.table(planRows);
        JTextField name = new JTextField(12);
        JTextField months = new JTextField("1", 3);
        JTextField price = new JTextField(7);
        JButton add = new JButton("Add plan");
        JButton remove = new JButton("Remove selected plan");
        add.addActionListener(e -> Dialogs.attempt(this, () -> {
            controller.addPlan(name.getText(), Form.whole(months, "months"), Form.number(price, "the price"));
            showPlans();
        }));
        remove.addActionListener(e -> Dialogs.attempt(this, () -> {
            if (table.getSelectedRow() >= 0) {
                controller.removePlan(plans.get(table.getSelectedRow()).getPlanId());
                showPlans();
            }
        }));
        showPlans();
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        row.add(new JLabel("Name"));
        row.add(name);
        row.add(new JLabel("Months"));
        row.add(months);
        row.add(new JLabel("Price"));
        row.add(price);
        row.add(add);
        row.add(remove);
        return new Form().row(Form.title("Membership Plans")).row(AdminHome.scroll(table, 560, 90)).row(row);
    }

    private void showPlans() {
        plans.clear();
        plans.addAll(controller.getPlans());
        planRows.setRowCount(0);
        newPlanBox.removeAllItems();
        for (MembershipPlan p : plans) {
            planRows.addRow(new Object[]{p.getPlanName(), p.getDurationMonths(), Format.money(p.getPrice())});
            newPlanBox.addItem(p.getPlanName());
        }
    }
}
