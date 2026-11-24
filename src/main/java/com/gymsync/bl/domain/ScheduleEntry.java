package com.gymsync.bl.domain;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * A class, session slot or trainer shift in the timetable. Created by Timetable; Information
 * Expert for clashes (BR-16). UC-10.
 */
public class ScheduleEntry {

    public static final String CLASS = "CLASS";
    public static final String SESSION = "SESSION";
    public static final String SHIFT = "SHIFT";

    public static final String SCHEDULED = "SCHEDULED";
    public static final String CANCELLED = "CANCELLED";

    private final int entryId;
    private String entryType;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private int capacity;
    private String status = SCHEDULED;
    private final GymArea area;
    private final Trainer leader;

    public ScheduleEntry(String entryType, Trainer leader, GymArea area, LocalDate date,
                         LocalTime startTime, LocalTime endTime, int capacity) {
        this.entryId = Ids.next("schedule_entries");
        this.entryType = entryType;
        this.leader = leader;
        this.area = area;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.capacity = capacity;
    }

    // addition (§11.4): restore constructor, used only by stores
    public ScheduleEntry(int entryId, String entryType, Trainer leader, GymArea area, LocalDate date,
                         LocalTime startTime, LocalTime endTime, int capacity, String status) {
        this.entryId = entryId;
        this.entryType = entryType;
        this.leader = leader;
        this.area = area;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.capacity = capacity;
        this.status = status;
    }

    /** BR-16: same date, overlapping times, same trainer or same area; cancelled entries never clash. */
    public boolean clashesWith(ScheduleEntry other) {
        if (other == this || CANCELLED.equals(status) || CANCELLED.equals(other.status) || !date.equals(other.date)) {
            return false;
        }
        boolean overlaps = startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
        boolean sameTrainer = leader != null && leader == other.leader;
        return overlaps && (area == other.area || sameTrainer);
    }

    public void cancel() {
        status = CANCELLED;
    }

    // addition (§11.4): getters for display and persistence
    public int getEntryId() {
        return entryId;
    }

    public String getEntryType() {
        return entryType;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getStatus() {
        return status;
    }

    public GymArea getArea() {
        return area;
    }

    public Trainer getLeader() {
        return leader;
    }
}
