package com.gymsync.persistence;

import com.gymsync.domain.AttendanceRecord;
import com.gymsync.domain.Ids;
import com.gymsync.domain.User;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * addition (§11.1): reads and snapshot-saves table attendance_records for AttendanceRegistry.
 */
public class AttendanceStore {

    private final Database db;

    public AttendanceStore(Database db) {
        this.db = db;
    }

    public List<AttendanceRecord> loadAll(IntFunction<User> findUser) {
        List<AttendanceRecord> records = new ArrayList<>();
        db.transaction(c -> Database.forEach(c, "SELECT * FROM attendance_records ORDER BY id", rs -> {
            records.add(new AttendanceRecord(rs.getInt("id"), findUser.apply(rs.getInt("user_id")),
                    Database.dateTime(rs, "check_in_time"), Database.dateTime(rs, "check_out_time"),
                    rs.getInt("visit_duration")));
            Ids.seed("attendance_records", rs.getInt("id"));
        }));
        return records;
    }

    public void saveAll(List<AttendanceRecord> records) {
        db.transaction(c -> {
            Database.clear(c, "attendance_records");
            for (AttendanceRecord r : records) {
                Database.insert(c, "attendance_records", r.getAttendanceId(), r.getPerson().getUserId(),
                        Database.text(r.getCheckInTime()), Database.text(r.getCheckOutTime()), r.getVisitDuration());
            }
        });
    }
}
