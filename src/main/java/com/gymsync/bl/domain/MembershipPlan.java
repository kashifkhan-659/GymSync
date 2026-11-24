package com.gymsync.bl.domain;

import java.time.LocalDate;

/**
 * A plan a member can buy (BR-3). Information Expert for the end date. UC-01, UC-09.
 */
public class MembershipPlan {

    private final int planId;
    private String planName;
    private int durationMonths;
    private double price;

    public MembershipPlan(String planName, int durationMonths, double price) {
        this.planId = Ids.next("membership_plans");
        this.planName = planName;
        this.durationMonths = durationMonths;
        this.price = price;
    }

    // addition (§11.4): restore constructor, used only by stores
    public MembershipPlan(int planId, String planName, int durationMonths, double price) {
        this.planId = planId;
        this.planName = planName;
        this.durationMonths = durationMonths;
        this.price = price;
    }

    public double getPrice() {
        return price;
    }

    /** BR-3: end date = start + duration months. */
    public LocalDate calculateEndDate(LocalDate startDate) {
        return startDate.plusMonths(durationMonths);
    }

    // addition (§11.4): getters for display and persistence
    public int getPlanId() {
        return planId;
    }

    public String getPlanName() {
        return planName;
    }

    public int getDurationMonths() {
        return durationMonths;
    }
}
