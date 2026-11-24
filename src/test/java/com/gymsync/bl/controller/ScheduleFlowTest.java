package com.gymsync.bl.controller;

import com.gymsync.app.AppContext;
import com.gymsync.bl.domain.GymArea;
import com.gymsync.bl.domain.ScheduleEntry;
import com.gymsync.bl.domain.Trainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** UC-10 main scenario, 5a, 6a, 6b and 3a, in SSD order. */
class ScheduleFlowTest {

    @TempDir
    Path dir;

    private final LocalDate monday = LocalDate.now().with(DayOfWeek.MONDAY);
    private String db;
    private AppContext ctx;
    private int ali;
    private int sana;
    private int omar;
    private GymArea studio;
    private GymArea mainFloor;

    @BeforeEach
    void setUp() {
        db = dir.resolve("uc10.db").toString();
        ctx = new AppContext(db);
        ctx.newSessionController().login("admin@gymsync.pk", "admin123");
        ali = ctx.getUsers().findByEmail("ali.trainer@gymsync.pk").getUserId();
        sana = ctx.getUsers().findByEmail("sana.trainer@gymsync.pk").getUserId();
        omar = ctx.getUsers().findByEmail("omar.trainer@gymsync.pk").getUserId();
        List<GymArea> areas = ctx.getTimetable().getAreas();
        mainFloor = areas.get(0);
        studio = areas.get(2);
    }

    @Test
    void weeklyClassForFourWeeks5a() {
        ScheduleController c = ctx.newScheduleController();
        assertFalse(c.selectSchedules().isEmpty());
        c.selectAddEntry();
        List<ScheduleEntry> entries = c.submitEntry(ScheduleEntry.CLASS, sana, studio.getAreaId(), monday.plusWeeks(1),
                LocalTime.of(10, 0), LocalTime.of(11, 0), 15, ScheduleController.WEEKLY_4);
        assertEquals(4, entries.size());
        c.confirmChange();

        AppContext reloaded = new AppContext(db);
        for (int week = 1; week <= 4; week++) {
            assertEquals(1, reloaded.getTimetable().getWeek(monday.plusWeeks(week)).size());
        }
        ctx.newSessionController().login("sana.trainer@gymsync.pk", "trainer123");
        assertTrue(ctx.newSessionController().getInbox().get(0).getMessage().startsWith("New class"));
    }

    @Test
    void clashIsShownAndNothingIsAdded6a() {
        ScheduleController c = ctx.newScheduleController();
        c.selectAddEntry();
        GymSyncException clash = assertThrows(GymSyncException.class, () -> c.submitEntry(ScheduleEntry.SESSION, ali,
                studio.getAreaId(), monday, LocalTime.of(9, 0), LocalTime.of(10, 0), 5, ScheduleController.NONE));
        assertTrue(clash.getMessage().contains("Ali Raza")); // his Monday shift on the main floor
        assertThrows(GymSyncException.class, c::confirmChange);
        assertThrows(GymSyncException.class, () -> c.submitEntry(ScheduleEntry.CLASS, 0, mainFloor.getAreaId(), monday,
                LocalTime.of(9, 0), LocalTime.of(10, 0), 10, ScheduleController.NONE)); // same area
    }

    @Test
    void trainerOnLeaveOrTooManyPeopleIsRefused6b() {
        ScheduleController c = ctx.newScheduleController();
        c.selectAddEntry();
        assertTrue(assertThrows(GymSyncException.class, () -> c.submitEntry(ScheduleEntry.CLASS, omar, studio.getAreaId(),
                monday.plusWeeks(1), LocalTime.of(7, 0), LocalTime.of(8, 0), 10, ScheduleController.NONE))
                .getMessage().contains("Ali Raza, Sana Malik"));
        assertThrows(GymSyncException.class, () -> c.submitEntry(ScheduleEntry.CLASS, sana, studio.getAreaId(),
                monday.plusWeeks(1), LocalTime.of(7, 0), LocalTime.of(8, 0), 99, ScheduleController.NONE));
    }

    @Test
    void cancelAnEntry3a() {
        ScheduleController c = ctx.newScheduleController();
        ScheduleEntry first = c.selectSchedules().get(0);
        c.cancelEntry(first.getEntryId());
        assertEquals(ScheduleEntry.CANCELLED, new AppContext(db).getTimetable().findEntry(first.getEntryId()).getStatus());
        assertThrows(GymSyncException.class, () -> c.cancelEntry(first.getEntryId()));
        Trainer leader = first.getLeader();
        assertNotNull(leader);
    }
}
