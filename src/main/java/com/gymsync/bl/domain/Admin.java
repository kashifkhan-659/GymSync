package com.gymsync.bl.domain;

import com.gymsync.bl.domain.report.Report;

import java.util.ArrayList;
import java.util.List;

/**
 * The front-desk administrator. Always allowed to check in. Keeps the reports it generated.
 * UC-08 to UC-12.
 */
public class Admin extends User {

    public static final String ROLE = "ADMIN";

    private String accessLevel;
    private final List<Report> reports = new ArrayList<>(); // addition (§11.5): "generates" association

    public Admin(String name, String email, String phone, String password, String accessLevel) {
        super(name, email, phone, password);
        this.accessLevel = accessLevel;
    }

    // addition (§11.4): restore constructor, used only by stores
    public Admin(int userId, String name, String email, String phone, String passwordHash, String photoPath,
                 String accessLevel) {
        super(userId, name, email, phone, passwordHash, photoPath);
        this.accessLevel = accessLevel;
    }

    @Override
    public String getRole() {
        return ROLE;
    }

    /** BR-17: the admin may always check in. */
    @Override
    public boolean canCheckIn() {
        return true;
    }

    // addition (§11.5)
    public void addReport(Report report) {
        reports.add(report);
    }

    // addition (§11.5)
    public List<Report> getReports() {
        return List.copyOf(reports);
    }

    // addition (§11.4): getter for display and persistence
    public String getAccessLevel() {
        return accessLevel;
    }
}
