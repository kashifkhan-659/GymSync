package com.gymsync.domain.report;

import com.gymsync.registry.AttendanceRegistry;
import com.gymsync.registry.UserRegistry;

/**
 * Visits per day, average visit length. UC-11.
 */
public class AttendanceReport extends Report {

    AttendanceReport() {
        super(ATTENDANCE);
    }

    @Override
    protected void collectData(UserRegistry users, AttendanceRegistry attendance) {
        // TODO Phase 6: Visits per day, average visit length.
    }
}