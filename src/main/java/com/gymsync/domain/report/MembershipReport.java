package com.gymsync.domain.report;

import com.gymsync.registry.AttendanceRegistry;
import com.gymsync.registry.UserRegistry;

/**
 * Count by status and plan, new memberships in range. UC-11.
 */
public class MembershipReport extends Report {

    MembershipReport() {
        super(MEMBERSHIP);
    }

    @Override
    protected void collectData(UserRegistry users, AttendanceRegistry attendance) {
        // TODO Phase 6: Count by status and plan, new memberships in range.
    }
}