package com.gymsync.bl.domain.report;

import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.domain.TrainingPlan;
import com.gymsync.bl.registry.AttendanceRegistry;
import com.gymsync.bl.registry.UserRegistry;

/**
 * Per trainer: active members / maximum, plans created and feedback sent in the range, visits. UC-11.
 */
public class TrainerWorkloadReport extends Report {

    TrainerWorkloadReport() {
        super(TRAINER_WORKLOAD);
    }

    @Override
    protected void collectData(UserRegistry users, AttendanceRegistry attendance) {
        setColumns("Trainer", "Status", "Members", "Max", "Plans created", "Feedback sent", "Visits");
        int members = 0;
        for (Trainer t : users.getAllTrainers()) {
            if (trainerId != 0 && t.getUserId() != trainerId) {
                continue;
            }
            long plans = t.getCreatedPlans().stream()
                    .filter(p -> !TrainingPlan.DRAFT.equals(p.getStatus()) && inRange(p.getStartDate())).count();
            long feedback = t.getGivenFeedback().stream()
                    .filter(f -> f.getSentTime() != null && inRange(f.getSentTime().toLocalDate())).count();
            int visits = attendance.countVisits(t, startDate, endDate);
            addRow(t.getName(), t.getStatus(), String.valueOf(t.getMemberCount()), String.valueOf(t.getMaxMembers()),
                    String.valueOf(plans), String.valueOf(feedback), String.valueOf(visits));
            addBar(t.getName(), t.getMemberCount());
            members += t.getMemberCount();
        }
        addTotal("Trainers", getRows().size());
        addTotal("Assigned members", members);
    }
}
