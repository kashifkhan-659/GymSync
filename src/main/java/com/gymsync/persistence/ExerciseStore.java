package com.gymsync.persistence;

import com.gymsync.domain.Exercise;
import com.gymsync.domain.Ids;

import java.util.ArrayList;
import java.util.List;

/**
 * addition (§11.1): reads and snapshot-saves table exercises for ExerciseLibrary.
 */
public class ExerciseStore {

    private final Database db;

    public ExerciseStore(Database db) {
        this.db = db;
    }

    public List<Exercise> loadAll() {
        List<Exercise> exercises = new ArrayList<>();
        db.transaction(c -> Database.forEach(c, "SELECT * FROM exercises ORDER BY id", rs -> {
            exercises.add(new Exercise(rs.getInt("id"), rs.getString("name"), rs.getString("type")));
            Ids.seed("exercises", rs.getInt("id"));
        }));
        return exercises;
    }

    public void saveAll(List<Exercise> exercises) {
        db.transaction(c -> {
            Database.clear(c, "exercises");
            for (Exercise e : exercises) {
                Database.insert(c, "exercises", e.getExerciseId(), e.getName(), e.getType());
            }
        });
    }
}
