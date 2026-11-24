package com.gymsync.bl.domain.report;

import com.gymsync.bl.domain.Member;
import com.gymsync.bl.registry.AttendanceRegistry;
import com.gymsync.bl.registry.UserRegistry;

/**
 * Per member: completed workouts, meals logged and visits in the range. UC-11.
 */
public class MemberActivityReport extends Report {

    MemberActivityReport() {
        super(MEMBER_ACTIVITY);
    }

    @Override
    protected void collectData(UserRegistry users, AttendanceRegistry attendance) {
        setColumns("Member", "Membership", "Workouts", "Meals logged", "Visits");
        long workouts = 0;
        long meals = 0;
        long visits = 0;
        for (Member m : filteredMembers(users)) {
            long w = m.getWorkoutLogs().stream().filter(x -> x.isComplete() && inRange(x.getDate())).count();
            long ml = m.getMealLogs().stream().filter(x -> x.isComplete() && inRange(x.getDate())).count();
            int v = attendance.countVisits(m, startDate, endDate);
            addRow(m.getName(), m.getActiveMembership() == null ? "inactive" : "active",
                    String.valueOf(w), String.valueOf(ml), String.valueOf(v));
            addBar(m.getName(), w);
            workouts += w;
            meals += ml;
            visits += v;
        }
        addTotal("Members", getRows().size());
        addTotal("Workouts", workouts);
        addTotal("Meals logged", meals);
        addTotal("Visits", visits);
    }
}
