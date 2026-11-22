package com.gymsync.domain.report;

import com.gymsync.registry.AttendanceRegistry;
import com.gymsync.registry.UserRegistry;

/**
 * Approved payments in range by method, refunds paid, net. UC-11.
 */
public class IncomeReport extends Report {

    IncomeReport() {
        super(INCOME);
    }

    @Override
    protected void collectData(UserRegistry users, AttendanceRegistry attendance) {
        // TODO Phase 6: Approved payments in range by method, refunds paid, net.
    }
}