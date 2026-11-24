package com.gymsync.bl.domain.report;

import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Membership;
import com.gymsync.bl.registry.AttendanceRegistry;
import com.gymsync.bl.registry.UserRegistry;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Memberships counted by plan and status, and new memberships started in the range. UC-11.
 */
public class MembershipReport extends Report {

    MembershipReport() {
        super(MEMBERSHIP);
    }

    @Override
    protected void collectData(UserRegistry users, AttendanceRegistry attendance) {
        setColumns("Plan", "Status", "Memberships");
        List<Member> members = filteredMembers(users);
        Map<String, Integer> counts = new TreeMap<>();
        int started = 0;
        for (Member m : members) {
            for (Membership ms : m.getMemberships()) {
                if (planId != 0 && ms.getPlan().getPlanId() != planId) {
                    continue;
                }
                counts.merge(ms.getPlan().getPlanName() + "|" + ms.getStatus(), 1, Integer::sum);
                addBar(ms.getStatus(), 1);
                if (inRange(ms.getStartDate())) {
                    started++;
                }
            }
        }
        counts.forEach((key, count) -> addRow(key.split("\\|")[0], key.split("\\|")[1], String.valueOf(count)));
        addTotal("Members", members.size());
        addTotal("Memberships", counts.values().stream().mapToInt(Integer::intValue).sum());
        addTotal("New in range", started);
    }
}
