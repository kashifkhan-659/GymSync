package com.gymsync.domain.report;

import com.gymsync.registry.AttendanceRegistry;
import com.gymsync.registry.UserRegistry;

/**
 * Per member: workouts, meals logged, visits. UC-11.
 */
public class MemberActivityReport extends Report {

    MemberActivityReport() {
        super(MEMBER_ACTIVITY);
    }

    @Override
    protected void collectData(UserRegistry users, AttendanceRegistry attendance) {
        // TODO Phase 6: Per member: workouts, meals logged, visits.
    }
}