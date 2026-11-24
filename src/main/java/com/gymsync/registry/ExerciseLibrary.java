package com.gymsync.registry;

import com.gymsync.domain.Exercise;
import com.gymsync.persistence.ExerciseStore;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure Fabrication: all exercises. Creator of Exercise. UC-03, UC-06.
 */
public class ExerciseLibrary {

    private final List<Exercise> exercises = new ArrayList<>();
    private final ExerciseStore store;

    // addition (§11.3)
    public ExerciseLibrary(ExerciseStore store) {
        this.store = store;
    }

    // addition (§11.3)
    public void load() {
        exercises.clear();
        exercises.addAll(store.loadAll());
    }

    // addition (§11.3)
    public void save() {
        store.saveAll(exercises);
    }

    public List<Exercise> getExercises() {
        return List.copyOf(exercises);
    }

    public Exercise findExercise(int exerciseId) {
        return exercises.stream().filter(e -> e.getExerciseId() == exerciseId).findFirst().orElse(null);
    }

    public Exercise addCustomExercise(String name, String type) {
        Exercise exercise = new Exercise(name, type);
        exercises.add(exercise);
        return exercise;
    }
}
