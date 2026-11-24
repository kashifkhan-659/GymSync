package com.gymsync.bl.domain;

import java.time.LocalDate;

/**
 * One body-weight reading. Feeds weight goals (BR-9) and the weight trend. UC-02, UC-05.
 */
public class BodyMeasurement {

    private final int measurementId;
    private LocalDate date;
    private double weight;

    BodyMeasurement(LocalDate date, double weight) {
        this.measurementId = Ids.next("body_measurements");
        this.date = date;
        this.weight = weight;
    }

    // addition (§11.4): restore constructor, used only by stores
    public BodyMeasurement(int measurementId, Member member, LocalDate date, double weight) {
        this.measurementId = measurementId;
        this.date = date;
        this.weight = weight;
        member.attach(this);
    }

    public double getWeight() {
        return weight;
    }

    // addition (§11.4): getters for display and persistence
    public int getMeasurementId() {
        return measurementId;
    }

    public LocalDate getDate() {
        return date;
    }
}
