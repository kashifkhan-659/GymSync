package com.gymsync.bl.controller;

import com.gymsync.app.AppContext;
import com.gymsync.bl.domain.AttendanceRecord;
import com.gymsync.bl.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** UC-12 main scenario, 2a, 2b and 2c, in SSD order. */
class AttendanceFlowTest {

    @TempDir
    Path dir;

    private String db;
    private AppContext ctx;

    @BeforeEach
    void setUp() {
        db = dir.resolve("uc12.db").toString();
        ctx = new AppContext(db);
        ctx.newSessionController().login("admin@gymsync.pk", "admin123");
    }

    private int id(String email) {
        return ctx.getUsers().findByEmail(email).getUserId();
    }

    @Test
    void checkInThenSecondScanChecksOut2c() {
        int ahmed = id("ahmed@gymsync.pk");
        AttendanceController c = ctx.newAttendanceController();
        User u = c.scanId(ahmed);
        assertEquals("MEMBER", u.getRole());
        assertEquals("membership ACTIVE", c.getStatusText());
        assertEquals(AttendanceController.CHECK_IN, c.confirmIdentity(ahmed));
        AttendanceRecord in = c.confirmCheckIn(ahmed);
        assertTrue(in.isOpen());

        AttendanceController later = ctx.newAttendanceController();
        later.scanId(ahmed);
        assertSame(in, later.getRecord()); // 2c: the open check-in is found
        assertEquals(AttendanceController.CHECK_OUT, later.confirmIdentity(ahmed));
        AttendanceRecord out = later.confirmCheckOut(ahmed);
        assertFalse(out.isOpen());

        AppContext reloaded = new AppContext(db);
        assertTrue(reloaded.getAttendance().isPresent(reloaded.getUsers().findUser(ahmed), LocalDate.now()));
        assertNull(reloaded.getAttendance().findOpenRecord(reloaded.getUsers().findUser(ahmed)));
    }

    @Test
    void trainerAndAdminMayCheckIn() {
        AttendanceController c = ctx.newAttendanceController();
        int ali = id("ali.trainer@gymsync.pk");
        assertEquals("TRAINER", c.scanId(ali).getRole());
        assertNotNull(c.confirmCheckIn(ali));
        int admin = id("admin@gymsync.pk");
        ctx.newAttendanceController().scanId(admin); // always allowed
    }

    @Test
    void unknownIdIsRejected2a() {
        assertThrows(GymSyncException.class, () -> ctx.newAttendanceController().scanId(9999));
        assertEquals(1, ctx.newAttendanceController().searchPeople("ayesha").size()); // search by name instead
    }

    @Test
    void frozenMemberAndTrainerOnLeaveAreRefused2b() {
        GymSyncException frozen = assertThrows(GymSyncException.class,
                () -> ctx.newAttendanceController().scanId(id("ayesha@gymsync.pk")));
        assertTrue(frozen.getMessage().contains("FROZEN"));
        assertTrue(assertThrows(GymSyncException.class,
                () -> ctx.newAttendanceController().scanId(id("bilal@gymsync.pk"))).getMessage().contains("EXPIRED"));
        assertTrue(assertThrows(GymSyncException.class,
                () -> ctx.newAttendanceController().scanId(id("omar.trainer@gymsync.pk"))).getMessage().contains("ON_LEAVE"));
    }
}
