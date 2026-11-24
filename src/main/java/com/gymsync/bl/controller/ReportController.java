package com.gymsync.bl.controller;

import com.gymsync.bl.domain.Admin;
import com.gymsync.bl.domain.MembershipPlan;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.bl.domain.report.Report;
import com.gymsync.bl.registry.AttendanceRegistry;
import com.gymsync.bl.registry.PlanCatalog;
import com.gymsync.bl.registry.UserRegistry;

import java.io.File;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.List;

/**
 * GRASP Controller for UC-11 Generate Reports (SD uc11). Report.create picks the subclass; each
 * subclass overrides collectData (polymorphism, no type switch).
 */
public class ReportController {

    public static final List<String> REPORT_TYPES = List.of(Report.MEMBERSHIP, Report.INCOME, Report.ATTENDANCE,
            Report.TRAINER_WORKLOAD, Report.MEMBER_ACTIVITY);
    public static final List<String> MEMBER_GROUPS = List.of(Report.ALL, Report.ACTIVE, Report.INACTIVE);
    public static final List<String> FORMATS = List.of(Report.CSV, Report.TXT);

    private Report report;

    private final Admin admin;
    private final UserRegistry users;
    private final AttendanceRegistry attendance;
    private final PlanCatalog planCatalog;

    // addition (§11.8b): the admin keeps the report history; PlanCatalog lists the plan filter
    public ReportController(Admin admin, UserRegistry users, AttendanceRegistry attendance, PlanCatalog planCatalog) {
        this.admin = admin;
        this.users = users;
        this.attendance = attendance;
        this.planCatalog = planCatalog;
    }

    // SD UC-11 steps 1-2
    public List<String> selectReports() {
        return REPORT_TYPES;
    }

    // SD UC-11 steps 3-4
    public void selectReportType(String reportType) {
        try {
            report = Report.create(reportType);
        } catch (IllegalArgumentException e) {
            throw new GymSyncException("Choose one of the report types.");
        }
    }

    // SD UC-11 steps 5-6
    public Report generateReport(LocalDate startDate, LocalDate endDate, int planId, int trainerId, String memberGroup) {
        if (report == null) {
            throw new GymSyncException("Choose a report type first.");
        }
        if (report.getGeneratedOn() != null) { // generating again: a new report for the history
            report = Report.create(report.getReportType());
        }
        report.setFilters(startDate, endDate, planId, trainerId, memberGroup);
        boolean valid = report.validateFilters();
        if (!valid) { // break 6a
            throw new GymSyncException("The end date is before the start date. Correct the dates.");
        }
        report.generate(users, attendance);
        admin.addReport(report);
        users.save(); // architecture §9: report history
        return report;
    }

    // SD UC-11 steps 7-8
    public File exportReport(String format) {
        if (report == null || report.getGeneratedOn() == null) {
            throw new GymSyncException("Generate the report first.");
        }
        try {
            return report.export(format);
        } catch (UncheckedIOException e) { // 8a (not drawn)
            throw new GymSyncException("The file could not be saved: " + e.getMessage() + ". Try again.");
        }
    }

    // ---- addition (§11.8): filter lists ----

    public List<MembershipPlan> getPlans() {
        return planCatalog.getPlans();
    }

    public List<Trainer> getTrainers() {
        return users.getAllTrainers();
    }
}
