package com.gymsync.bl.domain;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * One visit of any User. Created by AttendanceRegistry; Information Expert for visit length. UC-05, UC-08, UC-11, UC-12.
 */
public class AttendanceRecord {

    private final int attendanceId;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private int visitDuration;
    private final User person;

    public AttendanceRecord(User person, LocalDateTime checkInTime) {
        this.attendanceId = Ids.next("attendance_records");
        this.person = person;
        this.checkInTime = checkInTime;
    }

    // addition (§11.4): restore constructor, used only by stores
    public AttendanceRecord(int attendanceId, User person, LocalDateTime checkInTime, LocalDateTime checkOutTime,
                            int visitDuration) {
        this.attendanceId = attendanceId;
        this.person = person;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.visitDuration = visitDuration;
    }

    public boolean isOpen() {
        return checkOutTime == null;
    }

    /** UC-12 10a: a check-out earlier than the check-in is rejected. */
    public void checkOut(LocalDateTime time) {
        if (time.isBefore(checkInTime)) {
            throw new IllegalArgumentException("Check-out time cannot be before the check-in time.");
        }
        checkOutTime = time;
        visitDuration = calculateDuration();
    }

    /** Minutes between check-in and check-out; 0 while open. */
    public int calculateDuration() {
        return isOpen() ? 0 : (int) ChronoUnit.MINUTES.between(checkInTime, checkOutTime);
    }

    // addition (§11.4): getters for display and persistence
    public int getAttendanceId() {
        return attendanceId;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public LocalDateTime getCheckOutTime() {
        return checkOutTime;
    }

    public int getVisitDuration() {
        return visitDuration;
    }

    public User getPerson() {
        return person;
    }
}
