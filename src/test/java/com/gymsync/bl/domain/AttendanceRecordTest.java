package com.gymsync.bl.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/** UC-12 visit length and 10a. */
class AttendanceRecordTest {

    private final Admin admin = new Admin("Admin", "admin@t.pk", "0300", "admin123", "FULL");
    private final LocalDateTime nine = LocalDate.of(2026, 12, 1).atTime(9, 0);

    @Test
    void durationIsMinutesBetweenCheckInAndOut() {
        AttendanceRecord record = new AttendanceRecord(admin, nine);
        assertTrue(record.isOpen());
        assertEquals(0, record.calculateDuration());

        record.checkOut(nine.plusMinutes(90));
        assertFalse(record.isOpen());
        assertEquals(90, record.calculateDuration());
        assertEquals(90, record.getVisitDuration());
    }

    @Test
    void checkOutBeforeCheckInIsRejected() {
        AttendanceRecord record = new AttendanceRecord(admin, nine);
        assertThrows(IllegalArgumentException.class, () -> record.checkOut(nine.minusMinutes(1)));
        assertTrue(record.isOpen());
    }
}
