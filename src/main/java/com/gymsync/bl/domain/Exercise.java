package com.gymsync.bl.domain;

/**
 * An exercise in the library. Created by ExerciseLibrary. UC-03, UC-06.
 */
public class Exercise {

    private final int exerciseId;
    private String name;
    private String type;

    public Exercise(String name, String type) {
        this.exerciseId = Ids.next("exercises");
        this.name = name;
        this.type = type;
    }

    // addition (§11.4): restore constructor, used only by stores
    public Exercise(int exerciseId, String name, String type) {
        this.exerciseId = exerciseId;
        this.name = name;
        this.type = type;
    }

    // addition (§11.4): getters for display and persistence
    public int getExerciseId() {
        return exerciseId;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }
}
