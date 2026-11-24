package com.gymsync.bl.domain.report;

import com.gymsync.bl.domain.AttendanceRecord;
import com.gymsync.bl.registry.AttendanceRegistry;
import com.gymsync.bl.registry.UserRegistry;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Visits per day and the average visit length (members and trainers). The member filters do not
 * apply: a visit is counted for whoever came in. UC-11.
 */
public class AttendanceReport extends Report {

    AttendanceReport() {
        super(ATTENDANCE);
    }

    @Override
    protected void collectData(UserRegistry users, AttendanceRegistry attendance) {
        setColumns("Date", "Visits", "Average visit (min)");
        List<AttendanceRecord> records = attendance.getRecords(startDate, endDate);
        Map<LocalDate, int[]> byDay = new TreeMap<>(); // day -> {visits, closed visits, minutes}
        for (AttendanceRecord r : records) {
            int[] day = byDay.computeIfAbsent(r.getCheckInTime().toLocalDate(), k -> new int[3]);
            day[0]++;
            if (!r.isOpen()) {
                day[1]++;
                day[2] += r.getVisitDuration();
            }
        }
        int closed = 0;
        int minutes = 0;
        for (Map.Entry<LocalDate, int[]> e : byDay.entrySet()) {
            int[] d = e.getValue();
            addRow(e.getKey().toString(), String.valueOf(d[0]), d[1] == 0 ? "-" : String.valueOf(d[2] / d[1]));
            addBar(e.getKey().toString().substring(5), d[0]);
            closed += d[1];
            minutes += d[2];
        }
        addTotal("Visits", records.size());
        addTotal("Average visit (min)", closed == 0 ? 0 : Math.round((double) minutes / closed));
    }
}
