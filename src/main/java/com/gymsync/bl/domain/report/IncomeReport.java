package com.gymsync.bl.domain.report;

import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Payment;
import com.gymsync.bl.domain.Refund;
import com.gymsync.bl.registry.AttendanceRegistry;
import com.gymsync.bl.registry.UserRegistry;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Approved payments in the range by method, refunds paid in the range, and the net income. UC-11.
 */
public class IncomeReport extends Report {

    IncomeReport() {
        super(INCOME);
    }

    @Override
    protected void collectData(UserRegistry users, AttendanceRegistry attendance) {
        setColumns("Method", "Payments", "Amount (Rs)");
        List<Member> members = filteredMembers(users);
        Map<String, double[]> byMethod = new TreeMap<>(); // method -> {count, amount}
        for (Payment p : users.getPayments(startDate, endDate)) {
            if (Payment.APPROVED.equals(p.getStatus()) && counts(p, members)) {
                double[] sum = byMethod.computeIfAbsent(p.getMethod(), k -> new double[2]);
                sum[0]++;
                sum[1] += p.getAmount();
            }
        }
        double refunds = 0;
        int refundCount = 0;
        for (Payment p : users.getPayments(startDate.minusYears(10), endDate)) {
            Refund r = p.getRefund();
            if (r != null && Refund.PAID.equals(r.getStatus()) && inRange(r.getRefundDate()) && counts(p, members)) {
                refunds += r.getAmount();
                refundCount++;
            }
        }
        double income = 0;
        for (Map.Entry<String, double[]> e : byMethod.entrySet()) {
            addRow(e.getKey(), amount(e.getValue()[0]), amount(e.getValue()[1]));
            addBar(e.getKey(), e.getValue()[1]);
            income += e.getValue()[1];
        }
        if (refundCount > 0) {
            addRow("Refunds paid", String.valueOf(refundCount), "-" + amount(refunds));
            addBar("Refunds", refunds);
        }
        addTotal("Income", income);
        addTotal("Refunds", refunds);
        addTotal("Net", income - refunds);
    }

    private boolean counts(Payment p, List<Member> members) {
        return members.contains(p.getMembership().getMember())
                && (planId == 0 || p.getMembership().getPlan().getPlanId() == planId);
    }
}
