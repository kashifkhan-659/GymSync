package com.gymsync.app;

import com.gymsync.bl.controller.AttendanceController;
import com.gymsync.bl.controller.FeedbackController;
import com.gymsync.bl.controller.MembershipController;
import com.gymsync.bl.controller.ReportController;
import com.gymsync.bl.controller.ScheduleController;
import com.gymsync.bl.controller.TrainerAssignmentController;
import com.gymsync.bl.controller.GoalController;
import com.gymsync.bl.controller.PlanController;
import com.gymsync.bl.controller.MealController;
import com.gymsync.bl.controller.ProgressController;
import com.gymsync.bl.controller.RegistrationController;
import com.gymsync.bl.controller.SessionController;
import com.gymsync.bl.controller.WorkoutController;
import com.gymsync.bl.domain.Member;
import com.gymsync.bl.domain.Trainer;
import com.gymsync.db.AttendanceStore;
import com.gymsync.db.NotificationStore;
import com.gymsync.db.Database;
import com.gymsync.db.ExerciseStore;
import com.gymsync.db.FoodStore;
import com.gymsync.db.PlanStore;
import com.gymsync.db.Seeder;
import com.gymsync.db.TimetableStore;
import com.gymsync.db.UserStore;
import com.gymsync.bl.registry.AttendanceRegistry;
import com.gymsync.bl.registry.ExerciseLibrary;
import com.gymsync.bl.registry.FoodCatalog;
import com.gymsync.bl.registry.PlanCatalog;
import com.gymsync.bl.registry.Timetable;
import com.gymsync.bl.registry.UserRegistry;
import com.gymsync.bl.service.NotificationAdapter;
import com.gymsync.bl.service.PaymentGatewayAdapter;

/**
 * addition (§11.1): composition root. Opens the database, builds and loads the registries in the
 * start-up order of architecture §6, and seeds demo data on first run. The only place the adapters
 * are constructed; controllers get them as interfaces through the newXController() factories.
 */
public class AppContext {

    public static final String DEFAULT_DB = "data/gymsync.db";

    private final PlanCatalog planCatalog;
    private final ExerciseLibrary exerciseLibrary;
    private final FoodCatalog foodCatalog;
    private final UserRegistry users;
    private final Timetable timetable;
    private final AttendanceRegistry attendance;
    private final PaymentGatewayAdapter paymentGateway = new PaymentGatewayAdapter();
    private final NotificationAdapter notifier;
    private final Session session = new Session();

    public AppContext(String dbPath) {
        Database database = new Database(dbPath);
        planCatalog = new PlanCatalog(new PlanStore(database));
        exerciseLibrary = new ExerciseLibrary(new ExerciseStore(database));
        foodCatalog = new FoodCatalog(new FoodStore(database));
        users = new UserRegistry(new UserStore(database),
                planCatalog::findPlan, exerciseLibrary::findExercise, foodCatalog::findFood);
        timetable = new Timetable(new TimetableStore(database), users::findTrainer);
        attendance = new AttendanceRegistry(new AttendanceStore(database), users::findUser);
        notifier = new NotificationAdapter(new NotificationStore(database), users::findUser);

        planCatalog.load();
        exerciseLibrary.load();
        foodCatalog.load();
        users.load();
        timetable.load();
        attendance.load();
        notifier.load();
        notifier.retryFailed();

        if (users.getAllMembers().isEmpty()) {
            Seeder.seed(planCatalog, exerciseLibrary, foodCatalog, users, timetable, attendance, notifier);
        }
    }

    // ---- controller factories: a new controller each time a screen opens (architecture §5.6) ----

    public SessionController newSessionController() {
        return new SessionController(users, session, paymentGateway, notifier);
    }

    /** For a new user (nobody logged in) or a logged-in member buying a membership. */
    public RegistrationController newRegistrationController() {
        Member member = session.getUser() == null ? null : currentMember();
        return new RegistrationController(member, session, users, planCatalog, paymentGateway, notifier);
    }

    public GoalController newGoalController() {
        return new GoalController(currentMember(), users);
    }

    public WorkoutController newWorkoutController() {
        return new WorkoutController(currentMember(), exerciseLibrary, users);
    }

    public MealController newMealController() {
        return new MealController(currentMember(), foodCatalog, users);
    }

    public ProgressController newProgressController() {
        return new ProgressController(currentMember(), null, attendance, users);
    }

    /** UC-05 1a: the trainer's view; the member is chosen with selectMemberProgress. */
    public ProgressController newTrainerProgressController() {
        return new ProgressController(null, currentTrainer(), attendance, users);
    }

    public PlanController newPlanController() {
        return new PlanController(currentTrainer(), exerciseLibrary, notifier, users);
    }

    public FeedbackController newFeedbackController() {
        return new FeedbackController(currentTrainer(), notifier, users);
    }

    public AttendanceController newAttendanceController() {
        return new AttendanceController(users, attendance);
    }

    public TrainerAssignmentController newTrainerAssignmentController() {
        return new TrainerAssignmentController(users, attendance, notifier);
    }

    public MembershipController newMembershipController() {
        return new MembershipController(users, planCatalog, paymentGateway, notifier);
    }

    public ScheduleController newScheduleController() {
        return new ScheduleController(timetable, users, notifier);
    }

    public ReportController newReportController() {
        return new ReportController(users.findAdmin(session.getUser().getUserId()), users, attendance, planCatalog);
    }

    /** The logged-in trainer, looked up by id (architecture §5.4). */
    private Trainer currentTrainer() {
        return users.findTrainer(session.getUser().getUserId());
    }

    /** The logged-in member, looked up by id (architecture §5.4: never a cast). */
    private Member currentMember() {
        return users.findMemberById(session.getUser().getUserId());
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
