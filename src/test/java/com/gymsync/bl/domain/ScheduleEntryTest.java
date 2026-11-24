package com.gymsync.bl.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/** BR-16. */
class ScheduleEntryTest {

    private final LocalDate day = LocalDate.of(2026, 12, 1);
    private final GymArea floor = new GymArea("Main Floor", 40);
    private final GymArea studio = new GymArea("Studio A", 20);
    private final Trainer ali = new Trainer("Ali", "ali@t.pk", "0301", "trainer123", "Strength", 25, Trainer.ACTIVE);
    private final Trainer sana = new Trainer("Sana", "sana@t.pk", "0302", "trainer123", "Cardio", 25, Trainer.ACTIVE);

    private ScheduleEntry entry(Trainer leader, GymArea area, LocalDate date, int from, int to) {
        return new ScheduleEntry(ScheduleEntry.CLASS, leader, area, date, LocalTime.of(from, 0), LocalTime.of(to, 0), 10);
    }

    @Test
    void sameAreaOverlappingClashes() {
        assertTrue(entry(ali, floor, day, 9, 11).clashesWith(entry(sana, floor, day, 10, 12)));
        assertTrue(entry(null, floor, day, 9, 11).clashesWith(entry(null, floor, day, 10, 12)));
    }

    @Test
    void sameTrainerOverlappingClashesInAnotherArea() {
        assertTrue(entry(ali, floor, day, 9, 11).clashesWith(entry(ali, studio, day, 10, 12)));
    }

    @Test
    void noClashWhenTouchingDifferentDayDifferentPeopleOrCancelled() {
        ScheduleEntry base = entry(ali, floor, day, 9, 10);
        assertFalse(base.clashesWith(entry(ali, floor, day, 10, 11)));             // back to back
        assertFalse(base.clashesWith(entry(ali, floor, day.plusDays(1), 9, 10)));  // other day
        assertFalse(base.clashesWith(entry(sana, studio, day, 9, 10)));            // other trainer and area
        assertFalse(entry(null, floor, day, 9, 10).clashesWith(entry(null, studio, day, 9, 10)));

        ScheduleEntry cancelled = entry(ali, floor, day, 9, 10);
        cancelled.cancel();
        assertFalse(base.clashesWith(cancelled));
    }
}
