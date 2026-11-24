package com.gymsync.db;

import com.gymsync.bl.domain.GymArea;
import com.gymsync.bl.domain.Ids;
import com.gymsync.bl.domain.ScheduleEntry;
import com.gymsync.bl.domain.Trainer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

/**
 * addition (§11.1): reads and snapshot-saves tables gym_areas and schedule_entries for Timetable.
 */
public class TimetableStore {

    public record Loaded(List<GymArea> areas, List<ScheduleEntry> entries) {
    }

    private final Database db;

    public TimetableStore(Database db) {
        this.db = db;
    }

    public Loaded loadAll(IntFunction<Trainer> findTrainer) {
        Map<Integer, GymArea> areas = new LinkedHashMap<>();
        List<ScheduleEntry> entries = new ArrayList<>();
        db.transaction(c -> {
            Database.forEach(c, "SELECT * FROM gym_areas ORDER BY id", rs -> {
                areas.put(rs.getInt("id"), new GymArea(rs.getInt("id"), rs.getString("area_name"), rs.getInt("capacity")));
                Ids.seed("gym_areas", rs.getInt("id"));
            });
            Database.forEach(c, "SELECT * FROM schedule_entries ORDER BY id", rs -> {
                entries.add(new ScheduleEntry(rs.getInt("id"), rs.getString("entry_type"),
                        findTrainer.apply(rs.getInt("trainer_id")), areas.get(rs.getInt("area_id")),
                        Database.date(rs, "date"), Database.time(rs, "start_time"), Database.time(rs, "end_time"),
                        rs.getInt("capacity"), rs.getString("status")));
                Ids.seed("schedule_entries", rs.getInt("id"));
            });
        });
        return new Loaded(new ArrayList<>(areas.values()), entries);
    }

    public void saveAll(List<GymArea> areas, List<ScheduleEntry> entries) {
        db.transaction(c -> {
            Database.clear(c, "gym_areas", "schedule_entries");
            for (GymArea a : areas) {
                Database.insert(c, "gym_areas", a.getAreaId(), a.getAreaName(), a.getCapacity());
            }
            for (ScheduleEntry e : entries) {
                Database.insert(c, "schedule_entries", e.getEntryId(), e.getArea().getAreaId(),
                        e.getLeader() == null ? null : e.getLeader().getUserId(), e.getEntryType(),
                        Database.text(e.getDate()), Database.text(e.getStartTime()), Database.text(e.getEndTime()),
                        e.getCapacity(), e.getStatus());
            }
        });
    }
}
