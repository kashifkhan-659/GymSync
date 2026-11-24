package com.gymsync.bl.registry;

import com.gymsync.bl.domain.GymArea;
import com.gymsync.bl.domain.ScheduleEntry;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.db.TimetableStore;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.IntFunction;

/**
 * Pure Fabrication: the weekly timetable and the gym areas. Creator of ScheduleEntry. UC-10.
 */
public class Timetable {

    private final List<ScheduleEntry> entries = new ArrayList<>();
    private final List<GymArea> areas = new ArrayList<>();
    private final TimetableStore store;
    private final IntFunction<Trainer> findTrainer;

    // addition (§11.3): store + trainer lookup (UserRegistry loads first)
    public Timetable(TimetableStore store, IntFunction<Trainer> findTrainer) {
        this.store = store;
        this.findTrainer = findTrainer;
    }

    // addition (§11.3)
    public void load() {
        TimetableStore.Loaded loaded = store.loadAll(findTrainer);
        areas.clear();
        areas.addAll(loaded.areas());
        entries.clear();
        entries.addAll(loaded.entries());
    }

    // addition (§11.3)
    public void save() {
        store.saveAll(areas, entries);
    }

    /** Entries from Monday to Sunday of the week containing the date, by date and start time. */
    public List<ScheduleEntry> getWeek(LocalDate date) {
        LocalDate monday = date.with(DayOfWeek.MONDAY);
        LocalDate sunday = monday.plusDays(6);
        return entries.stream()
                .filter(e -> !e.getDate().isBefore(monday) && !e.getDate().isAfter(sunday))
                .sorted(Comparator.comparing(ScheduleEntry::getDate).thenComparing(ScheduleEntry::getStartTime))
                .toList();
    }

    public GymArea findArea(int areaId) {
        return areas.stream().filter(a -> a.getAreaId() == areaId).findFirst().orElse(null);
    }

    /** Creates the entry without adding it; the controller clash-checks it first (UC-10). */
    public ScheduleEntry createEntry(String entryType, Trainer trainer, GymArea area, LocalDate date,
                                     LocalTime startTime, LocalTime endTime, int capacity) {
        return new ScheduleEntry(entryType, trainer, area, date, startTime, endTime, capacity);
    }

    public List<ScheduleEntry> findClashes(ScheduleEntry entry) {
        return entries.stream().filter(e -> e.clashesWith(entry)).toList();
    }

    public void addEntry(ScheduleEntry entry) {
        entries.add(entry);
    }

    public void removeEntry(ScheduleEntry entry) {
        entries.remove(entry);
    }

    // addition (§11.3): UC-10 3a, cancel an entry by id
    public ScheduleEntry findEntry(int entryId) {
        return entries.stream().filter(e -> e.getEntryId() == entryId).findFirst().orElse(null);
    }

    // addition (§11.3): the area list of the entry form
    public List<GymArea> getAreas() {
        return List.copyOf(areas);
    }

    // addition (§11.3): Timetable creates the areas it holds (used by the seeder)
    public GymArea addArea(String areaName, int capacity) {
        GymArea area = new GymArea(areaName, capacity);
        areas.add(area);
        return area;
    }
}
