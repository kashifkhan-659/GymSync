package com.gymsync.bl.domain.report;

import com.gymsync.bl.domain.Ids;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.registry.AttendanceRegistry;
import com.gymsync.bl.registry.UserRegistry;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Abstract report. Template method: generate() calls the subclass's collectData().
 * create(type) picks the subclass from a map (polymorphism, no type switch). UC-11.
 */
public abstract class Report {

    public static final String MEMBERSHIP = "MEMBERSHIP";
    public static final String INCOME = "INCOME";
    public static final String ATTENDANCE = "ATTENDANCE";
    public static final String TRAINER_WORKLOAD = "TRAINER_WORKLOAD";
    public static final String MEMBER_ACTIVITY = "MEMBER_ACTIVITY";

    public static final String ALL = "ALL";
    public static final String ACTIVE = "ACTIVE";
    public static final String INACTIVE = "INACTIVE";

    public static final String CSV = "CSV";
    public static final String TXT = "TXT";

    private static final Map<String, Supplier<Report>> TYPES = Map.of(
            MEMBERSHIP, MembershipReport::new,
            INCOME, IncomeReport::new,
            ATTENDANCE, AttendanceReport::new,
            TRAINER_WORKLOAD, TrainerWorkloadReport::new,
            MEMBER_ACTIVITY, MemberActivityReport::new);

    protected int reportId;
    protected String reportType;
    protected LocalDate startDate;
    protected LocalDate endDate;
    protected int planId;
    protected int trainerId;
    protected String memberGroup;
    protected LocalDateTime generatedOn;

    // addition (§11.5): report result
    private final List<String> columns = new ArrayList<>();
    private final List<List<String>> rows = new ArrayList<>();
    private final Map<String, Double> totals = new LinkedHashMap<>();
    private final Map<String, Double> chart = new LinkedHashMap<>();

    protected Report(String reportType) {
        this.reportId = Ids.next("reports");
        this.reportType = reportType;
    }

    public static Report create(String reportType) {
        Supplier<Report> maker = TYPES.get(reportType);
        if (maker == null) {
            throw new IllegalArgumentException("Unknown report type: " + reportType);
        }
        return maker.get();
    }

    // addition (§11.4): restore for stores (a factory, because the subclass is chosen by type)
    public static Report restore(int reportId, String reportType, LocalDate startDate, LocalDate endDate,
                                 int planId, int trainerId, String memberGroup, LocalDateTime generatedOn) {
        Report report = create(reportType);
        report.reportId = reportId;
        report.setFilters(startDate, endDate, planId, trainerId, memberGroup);
        report.generatedOn = generatedOn;
        return report;
    }

    /** planId and trainerId 0 = all; memberGroup ALL / ACTIVE / INACTIVE. */
    public void setFilters(LocalDate startDate, LocalDate endDate, int planId, int trainerId, String memberGroup) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.planId = planId;
        this.trainerId = trainerId;
        this.memberGroup = memberGroup;
    }

    /** UC-11 6a: both dates given and the end date not before the start date. */
    public boolean validateFilters() {
        return startDate != null && endDate != null && !endDate.isBefore(startDate);
    }

    public void generate(UserRegistry users, AttendanceRegistry attendance) {
        columns.clear();
        rows.clear();
        totals.clear();
        chart.clear();
        collectData(users, attendance);
        generatedOn = LocalDateTime.now();
    }

    protected abstract void collectData(UserRegistry users, AttendanceRegistry attendance);

    /** Writes exports/<type>_<id>.csv or .txt and returns the file. */
    public File export(String format) {
        boolean csv = CSV.equalsIgnoreCase(format);
        File dir = new File("exports");
        dir.mkdirs();
        File file = new File(dir, reportType.toLowerCase() + "_" + reportId + (csv ? ".csv" : ".txt"));
        List<String> lines = new ArrayList<>();
        lines.add(line(columns, csv));
        rows.forEach(row -> lines.add(line(row, csv)));
        totals.forEach((name, value) -> lines.add(line(List.of(name, String.valueOf(value)), csv)));
        try {
            Files.write(file.toPath(), lines);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        }
        return file;
    }

    private static String line(List<String> cells, boolean csv) {
        if (!csv) {
            return String.join("\t", cells);
        }
        return cells.stream()
                .map(c -> c.contains(",") || c.contains("\"") ? "\"" + c.replace("\"", "\"\"") + "\"" : c)
                .collect(Collectors.joining(","));
    }

    // addition (§11.5): used by subclasses in collectData()
    protected void setColumns(String... names) {
        columns.clear();
        columns.addAll(List.of(names));
    }

    protected void addRow(String... cells) {
        rows.add(List.of(cells));
    }

    protected void addTotal(String name, double value) {
        totals.put(name, value);
    }

    protected void addBar(String label, double value) {
        chart.merge(label, value, Double::sum);
    }

    /** Members that pass the filters: memberGroup (ALL / ACTIVE / INACTIVE), planId and trainerId (0 = all). */
    protected List<Member> filteredMembers(UserRegistry users) {
        return users.getAllMembers().stream()
                .filter(m -> ALL.equals(memberGroup) || memberGroup == null
                        || (ACTIVE.equals(memberGroup) == (m.getActiveMembership() != null)))
                .filter(m -> planId == 0 || m.getMemberships().stream().anyMatch(ms -> ms.getPlan().getPlanId() == planId))
                .filter(m -> trainerId == 0 || (m.getCurrentTrainer() != null && m.getCurrentTrainer().getUserId() == trainerId))
                .toList();
    }

    protected boolean inRange(LocalDate date) {
        return date != null && !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    /** Whole numbers with thousands separators, e.g. "11,000". */
    protected static String amount(double value) {
        return String.format(Locale.US, "%,.0f", value);
    }

    // addition (§11.5): the bar chart shown with the table
    public Map<String, Double> getChart() {
        return new LinkedHashMap<>(chart);
    }

    // addition (§11.5): getters for the result
    public List<String> getColumns() {
        return List.copyOf(columns);
    }

    public List<List<String>> getRows() {
        return List.copyOf(rows);
    }

    public Map<String, Double> getTotals() {
        return new LinkedHashMap<>(totals);
    }

    // addition (§11.4): getters for display and persistence
    public int getReportId() {
        return reportId;
    }

    public String getReportType() {
        return reportType;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public int getPlanId() {
        return planId;
    }

    public int getTrainerId() {
        return trainerId;
    }

    public String getMemberGroup() {
        return memberGroup;
    }

    public LocalDateTime getGeneratedOn() {
        return generatedOn;
    }
}
