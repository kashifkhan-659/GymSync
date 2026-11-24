package com.gymsync.app;

import com.gymsync.persistence.AttendanceStore;
import com.gymsync.persistence.Database;
import com.gymsync.persistence.ExerciseStore;
import com.gymsync.persistence.FoodStore;
import com.gymsync.persistence.PlanStore;
import com.gymsync.persistence.Seeder;
import com.gymsync.persistence.TimetableStore;
import com.gymsync.persistence.UserStore;
import com.gymsync.registry.AttendanceRegistry;
import com.gymsync.registry.ExerciseLibrary;
import com.gymsync.registry.FoodCatalog;
import com.gymsync.registry.PlanCatalog;
import com.gymsync.registry.Timetable;
import com.gymsync.registry.UserRegistry;

/**
 * addition (§11.1): composition root. Opens the database, builds and loads the registries in the
 * start-up order of architecture §6, and seeds demo data on first run. Adapters and controller
 * factories are added in Phase 3 onwards.
 */
public class AppContext {

    public static final String DEFAULT_DB = "data/gymsync.db";

    private final PlanCatalog planCatalog;
    private final ExerciseLibrary exerciseLibrary;
    private final FoodCatalog foodCatalog;
    private final UserRegistry users;
    private final Timetable timetable;
    private final AttendanceRegistry attendance;

    public AppContext(String dbPath) {
        Database database = new Database(dbPath);
        planCatalog = new PlanCatalog(new PlanStore(database));
        exerciseLibrary = new ExerciseLibrary(new ExerciseStore(database));
        foodCatalog = new FoodCatalog(new FoodStore(database));
        users = new UserRegistry(new UserStore(database),
                planCatalog::findPlan, exerciseLibrary::findExercise, foodCatalog::findFood);
        timetable = new Timetable(new TimetableStore(database), users::findTrainer);
        attendance = new AttendanceRegistry(new AttendanceStore(database), users::findUser);

        planCatalog.load();
        exerciseLibrary.load();
        foodCatalog.load();
        users.load();
        timetable.load();
        attendance.load();

        if (users.getAllMembers().isEmpty()) {
            Seeder.seed(planCatalog, exerciseLibrary, foodCatalog, users, timetable, attendance);
        }
    }

    public PlanCatalog getPlanCatalog() {
        return planCatalog;
    }

    public ExerciseLibrary getExerciseLibrary() {
        return exerciseLibrary;
    }

    public FoodCatalog getFoodCatalog() {
        return foodCatalog;
    }

    public UserRegistry getUsers() {
        return users;
    }

    public Timetable getTimetable() {
        return timetable;
    }

    public AttendanceRegistry getAttendance() {
        return attendance;
    }
}
