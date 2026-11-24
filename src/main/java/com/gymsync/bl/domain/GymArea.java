package com.gymsync.bl.domain;

/**
 * A room or zone of the gym where schedule entries are held. UC-10.
 */
public class GymArea {

    private final int areaId;
    private String areaName;
    private int capacity;

    public GymArea(String areaName, int capacity) {
        this.areaId = Ids.next("gym_areas");
        this.areaName = areaName;
        this.capacity = capacity;
    }

    // addition (§11.4): restore constructor, used only by stores
    public GymArea(int areaId, String areaName, int capacity) {
        this.areaId = areaId;
        this.areaName = areaName;
        this.capacity = capacity;
    }

    // addition (§11.4): getters for display and persistence
    public int getAreaId() {
        return areaId;
    }

    public String getAreaName() {
        return areaName;
    }

    public int getCapacity() {
        return capacity;
    }
}
