package com.gymsync.bl.controller;

import com.gymsync.app.AppContext;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.domain.TrainerAssignment;
import com.gymsync.bl.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** UC-08 main scenario, 1a and 6a, in SSD order. */
class TrainerAssignmentFlowTest {

    @TempDir
    Path dir;

    private final LocalDate today = LocalDate.now();
    private String db;
    private AppContext ctx;
    private Trainer ali;

    @BeforeEach
    void setUp() {
        db = dir.resolve("uc08.db").toString();
        ctx = new AppContext(db);
        ctx.newSessionController().login("admin@gymsync.pk", "admin123");
        ali = ctx.getUsers().findTrainer(ctx.getUsers().findByEmail("ali.trainer@gymsync.pk").getUserId());
    }

    @Test
    void absentTrainerNeedsAReasonAsSubstitute6a() {
        TrainerAssignmentController c = ctx.newTrainerAssignmentController();
        Member bilal = c.searchMember("bilal");
        assertEquals("Sana Malik", c.getCurrentTrainer().getName());
        List<Trainer> trainers = c.viewTrainers(bilal.getUserId());
        assertEquals(List.of("Ali Raza", "Sana Malik"), trainers.stream().map(User::getName).toList());
        assertFalse(c.isPresentToday(ali)); // nobody checked in yet today

        assertFalse(c.selectTrainer(ali.getUserId())); // 6a: not present
        assertTrue(c.getAlternatives().isEmpty());
        assertThrows(GymSyncException.class, () -> c.confirmAssignment(bilal.getUserId(), ali.getUserId(), today, null));
        c.setSubstituteReason("Ali arrives at 4 pm today");
        TrainerAssignment a = c.confirmAssignment(bilal.getUserId(), ali.getUserId(), today, null);
        assertEquals("Ali arrives at 4 pm today", a.getReason());

        Member reloaded = new AppContext(db).getUsers().findMember("bilal");
        assertEquals("Ali Raza", reloaded.getCurrentTrainer().getName());
        assertEquals(1, reloaded.getAssignments().stream().filter(TrainerAssignment::isActive).count());
        assertEquals("Ali arrives at 4 pm today", reloaded.getAssignments().get(1).getReason());
    }

    @Test
    void presentTrainerWithRoomIsAssignedDirectly() {
        AttendanceController desk = ctx.newAttendanceController();
        desk.scanId(ali.getUserId());
        desk.confirmCheckIn(ali.getUserId());

        TrainerAssignmentController c = ctx.newTrainerAssignmentController();
        Member bilal = c.searchMember("bilal@gymsync.pk");
        c.viewTrainers(bilal.getUserId());
        assertTrue(c.isPresentToday(ali));
        assertTrue(c.selectTrainer(ali.getUserId()));
        c.confirmAssignment(bilal.getUserId(), ali.getUserId(), today, today.plusWeeks(2)); // temporary, no reason needed
        assertEquals(3, ali.getMemberCount());

        ctx.newSessionController().login("ali.trainer@gymsync.pk", "trainer123");
        assertTrue(ctx.newSessionController().getInbox().get(0).getMessage().contains("Bilal Ahmed is assigned"));
    }

    @Test
    void unknownMemberIsRejected1a() {
        assertThrows(GymSyncException.class, () -> ctx.newTrainerAssignmentController().searchMember("nobody"));
    }
}
