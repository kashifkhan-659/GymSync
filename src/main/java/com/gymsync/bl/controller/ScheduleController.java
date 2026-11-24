package com.gymsync.bl.controller;

import com.gymsync.bl.domain.GymArea;
import com.gymsync.bl.domain.ScheduleEntry;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.registry.Timetable;
import com.gymsync.bl.registry.UserRegistry;
import com.gymsync.bl.service.INotificationService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * GRASP Controller for UC-10 Manage Schedules (SD uc10).
 */
public class ScheduleController {

    public static final String NONE = "NONE";
    public static final String WEEKLY_4 = "WEEKLY_4";
    public static final List<String> REPEATS = List.of(NONE, WEEKLY_4);
    public static final List<String> ENTRY_TYPES = List.of(ScheduleEntry.CLASS, ScheduleEntry.SESSION, ScheduleEntry.SHIFT);

    private final List<ScheduleEntry> newEntries = new ArrayList<>();
    private Trainer trainer;

    private final Timetable timetable;
    private final UserRegistry users;
    private final INotificationService notifier;

    public ScheduleController(Timetable timetable, UserRegistry users, INotificationService notifier) {
        this.timetable = timetable;
        this.users = users;
        this.notifier = notifier;
    }

    // SD UC-10 steps 1-2
    public List<ScheduleEntry> selectSchedules() {
        return timetable.getWeek(LocalDate.now());
    }

    // SD UC-10 steps 3-4
    public void selectAddEntry() {
        newEntries.clear();
        trainer = null;
    }

    // SD UC-10 steps 5-6: trainerId 0 = no trainer; repeat NONE or WEEKLY_4 (5a)
    public List<ScheduleEntry> submitEntry(String entryType, int trainerId, int areaId, LocalDate date,
                                           LocalTime startTime, LocalTime endTime, int capacity, String repeat) {
        newEntries.clear();
        Trainer t = trainerId == 0 ? null : users.findTrainer(trainerId);
        GymArea area = timetable.findArea(areaId);
        checkEntry(trainerId, t, area, date, startTime, endTime, capacity);
        trainer = t;
        int weeks = WEEKLY_4.equals(repeat) ? 4 : 1;
        List<String> clashText = new ArrayList<>();
        for (int i = 0; i < weeks; i++) { // loop: one date, or each date of the repeat (5a)
            ScheduleEntry e = timetable.createEntry(entryType, t, area, date.plusWeeks(i), startTime, endTime, capacity);
            List<ScheduleEntry> clashes = timetable.findClashes(e);
            clashes.forEach(c -> clashText.add(describe(c)));
            newEntries.add(e);
        }
        if (!clashText.isEmpty()) { // break 6a
            newEntries.clear();
            throw new GymSyncException("Clash with: " + String.join("; ", clashText)
                    + ". Change the time, trainer or area and submit again.");
        }
        return List.copyOf(newEntries);
    }

    // SD UC-10 steps 7-9
    public void confirmChange() {
        if (newEntries.isEmpty()) {
            throw new GymSyncException("Submit an entry without clashes first.");
        }
        for (ScheduleEntry e : newEntries) {
            timetable.addEntry(e);
        }
        if (trainer != null) {
            ScheduleEntry first = newEntries.get(0);
            notifier.notify(trainer, "New " + first.getEntryType().toLowerCase() + " for you in "
                    + first.getArea().getAreaName() + ": " + newEntries.stream().map(e -> e.getDate().toString())
                    .collect(Collectors.joining(", ")) + " at " + first.getStartTime() + "-" + first.getEndTime() + ".");
        }
        timetable.save(); // architecture §9
        newEntries.clear();
    }

    // ---- addition (§11.8): 3a cancel, other weeks, form lists ----

    public void cancelEntry(int entryId) {
        ScheduleEntry e = timetable.findEntry(entryId);
        if (e == null || ScheduleEntry.CANCELLED.equals(e.getStatus())) {
            throw new GymSyncException("Choose a scheduled entry to cancel.");
        }
        e.cancel();
        if (e.getLeader() != null) {
            notifier.notify(e.getLeader(), "Cancelled: " + e.getEntryType().toLowerCase() + " on " + e.getDate()
                    + " at " + e.getStartTime() + " in " + e.getArea().getAreaName() + ".");
        }
        timetable.save();
    }

    public List<ScheduleEntry> viewWeek(LocalDate anyDayOfWeek) {
        return timetable.getWeek(anyDayOfWeek);
    }

    public List<Trainer> getTrainers() {
        return users.getAllTrainers();
    }

    public List<GymArea> getAreas() {
        return timetable.getAreas();
    }

    /** BR-16 capacity, valid times, 6b trainer on leave (not drawn). */
    private void checkEntry(int trainerId, Trainer t, GymArea area, LocalDate date, LocalTime start, LocalTime end,
                            int capacity) {
        if (area == null || date == null || start == null || end == null || !start.isBefore(end)) {
            throw new GymSyncException("Choose an area, a date, and a start time before the end time.");
        }
        if (capacity < 1 || capacity > area.getCapacity()) {
            throw new GymSyncException("Capacity must be 1 to " + area.getCapacity() + " for " + area.getAreaName() + ".");
        }
        if (trainerId != 0 && (t == null || !Trainer.ACTIVE.equals(t.getStatus()))) { // 6b
            throw new GymSyncException((t == null ? "That trainer" : t.getName()) + " is not available (on leave or "
                    + "inactive). Available trainers: " + users.getActiveTrainers().stream().map(Trainer::getName)
                    .collect(Collectors.joining(", ")) + ".");
        }
    }

    private static String describe(ScheduleEntry e) {
        return e.getEntryType().toLowerCase() + " on " + e.getDate() + " " + e.getStartTime() + "-" + e.getEndTime()
                + " in " + e.getArea().getAreaName() + (e.getLeader() == null ? "" : " with " + e.getLeader().getName());
    }
}
