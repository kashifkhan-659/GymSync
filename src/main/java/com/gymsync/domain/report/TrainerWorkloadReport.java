package com.gymsync.domain.report;

import com.gymsync.registry.AttendanceRegistry;
import com.gymsync.registry.UserRegistry;

/**
 * Per trainer: active members / max, plans created, feedback sent, visits. UC-11.
 */
public class TrainerWorkloadReport extends Report {

    TrainerWorkloadReport() {
        super(TRAINER_WORKLOAD);
    }

    @Override
    protected void collectData(UserRegistry users, AttendanceRegistry attendance) {
        // TODO Phase 6: Per trainer: active members / max, plans created, feedback sent, visits.
    }
}