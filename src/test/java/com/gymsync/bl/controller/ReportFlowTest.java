package com.gymsync.bl.controller;

import com.gymsync.app.AppContext;
import com.gymsync.bl.domain.report.Report;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** UC-11 main scenario for all five report types, 6a, filters and export, in SSD order. */
class ReportFlowTest {

    @TempDir
    Path dir;

    private final LocalDate today = LocalDate.now();
    private String db;
    private AppContext ctx;

    @BeforeEach
    void setUp() {
        db = dir.resolve("uc11.db").toString();
        ctx = new AppContext(db);
        ctx.newSessionController().login("admin@gymsync.pk", "admin123");
    }

    @Test
    void everyReportTypeHasRowsAChartAndExports() throws Exception {
        ReportController c = ctx.newReportController();
        assertEquals(5, c.selectReports().size());
        for (String type : c.selectReports()) {
            c.selectReportType(type);
            Report r = c.generateReport(today.minusDays(30), today, 0, 0, Report.ALL);
            assertEquals(type, r.getReportType());
            assertFalse(r.getRows().isEmpty(), type);
            assertFalse(r.getChart().isEmpty(), type);
            File csv = c.exportReport(Report.CSV);
            assertTrue(Files.readAllLines(csv.toPath()).size() > 1, type);
            Files.delete(csv.toPath());
        }
        assertEquals(5, new AppContext(db).getUsers().findAdmin(
                ctx.getUsers().findByEmail("admin@gymsync.pk").getUserId()).getReports().size()); // history saved
    }

    @Test
    void incomeTotalsAndTxtExport() throws Exception {
        ReportController c = ctx.newReportController();
        c.selectReportType(Report.INCOME);
        Report r = c.generateReport(today.minusDays(30), today, 0, 0, Report.ALL);
        assertEquals(4000, r.getTotals().get("Income"), 0.01); // Ayesha's monthly plan, 10 days ago
        assertEquals(r.getTotals().get("Income") - r.getTotals().get("Refunds"), r.getTotals().get("Net"), 0.01);
        File txt = c.exportReport(Report.TXT);
        assertTrue(txt.getName().endsWith(".txt"));
        Files.delete(txt.toPath());
    }

    @Test
    void filtersNarrowTheMembers() {
        ReportController c = ctx.newReportController();
        int ali = ctx.getUsers().findByEmail("ali.trainer@gymsync.pk").getUserId();
        c.selectReportType(Report.MEMBER_ACTIVITY);
        assertEquals(2, c.generateReport(today.minusDays(30), today, 0, ali, Report.ALL).getRows().size());
        List<List<String>> inactive = c.generateReport(today.minusDays(30), today, 0, 0, Report.INACTIVE).getRows();
        assertEquals(List.of("Ayesha Siddiqui", "Bilal Ahmed"), inactive.stream().map(row -> row.get(0)).toList());
        assertTrue(c.generateReport(today.minusDays(30), today, 0, 0, Report.ACTIVE).getRows().stream()
                .allMatch(row -> row.get(1).equals("active")));
    }

    @Test
    void endBeforeStartIsRejected6a() {
        ReportController c = ctx.newReportController();
        c.selectReportType(Report.ATTENDANCE);
        assertThrows(GymSyncException.class, () -> c.generateReport(today, today.minusDays(1), 0, 0, Report.ALL));
        assertThrows(GymSyncException.class, () -> c.exportReport(Report.CSV)); // nothing generated
    }
}
