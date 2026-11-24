package com.gymsync.registry;

import com.gymsync.domain.AttendanceRecord;
import com.gymsync.domain.User;
import com.gymsync.persistence.AttendanceStore;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * Pure Fabrication: holds all visits. Creator of AttendanceRecord. UC-05, UC-08, UC-11, UC-12.
 */
public class AttendanceRegistry {

    private final List<AttendanceRecord> records = new ArrayList<>();
    private final AttendanceStore store;
    private final IntFunction<User> findUser;

    // addition (§11.3): store + user lookup (UserRegistry loads first)
    public AttendanceRegistry(AttendanceStore store, IntFunction<User> findUser) {
        this.store = store;
        this.findUser = findUser;
    }

    // addition (§11.3)
    public void load() {
        records.clear();
        records.addAll(store.loadAll(findUser));
    }

    // addition (§11.3)
    public void save() {
        store.saveAll(records);
    }

    /** BR-17: at most one open check-in per person. Null when none. */
    public AttendanceRecord findOpenRecord(User person) {
        return records.stream()
                .filter(r -> r.isOpen() && isFor(r, person))
                .reduce((first, second) -> second)
                .orElse(null);
    }

    public AttendanceRecord createCheckIn(User person, LocalDateTime time) {
        AttendanceRecord record = new AttendanceRecord(person, time);
        records.add(record);
        return record;
    }

    /** Checked in on that date (UC-08: trainer present today). */
    public boolean isPresent(User person, LocalDate date) {
        return records.stream().anyMatch(r -> isFor(r, person) && r.getCheckInTime().toLocalDate().equals(date));
    }

    public int countVisits(User person, LocalDate startDate, LocalDate endDate) {
        return (int) getRecords(startDate, endDate).stream().filter(r -> isFor(r, person)).count();
    }

    /** Visits whose check-in date is within the range, inclusive. */
    public List<AttendanceRecord> getRecords(LocalDate startDate, LocalDate endDate) {
        return records.stream().filter(r -> {
            LocalDate day = r.getCheckInTime().toLocalDate();
            return !day.isBefore(startDate) && !day.isAfter(endDate);
        }).toList();
    }

    private static boolean isFor(AttendanceRecord record, User person) {
        return record.getPerson().getUserId() == person.getUserId();
    }
}
