package com.gymsync.bl.domain.report;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Report.create picks the subclass by type; UC-11 6a. */
class ReportTest {

    @Test
    void createPicksSubclassByType() {
        assertEquals(IncomeReport.class, Report.create(Report.INCOME).getClass());
        assertEquals(TrainerWorkloadReport.class, Report.create(Report.TRAINER_WORKLOAD).getClass());
        assertThrows(IllegalArgumentException.class, () -> Report.create("NOPE"));
    }

    @Test
    void endDateBeforeStartDateIsInvalid() {
        Report report = Report.create(Report.MEMBERSHIP);
        LocalDate start = LocalDate.of(2026, 11, 1);
        report.setFilters(start, start.minusDays(1), 0, 0, Report.ALL);
        assertFalse(report.validateFilters());
        report.setFilters(start, start.plusDays(29), 0, 0, Report.ALL);
        assertTrue(report.validateFilters());
    }
}
