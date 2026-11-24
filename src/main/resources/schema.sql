-- GymSync schema (architecture.md §6). Dates and times are ISO text.
-- Foreign keys are declared for documentation; PRAGMA foreign_keys stays off (snapshot saves rewrite tables).

CREATE TABLE IF NOT EXISTS members (
    id INTEGER PRIMARY KEY, name TEXT, email TEXT, phone TEXT, password_hash TEXT, photo_path TEXT,
    date_of_birth TEXT);

CREATE TABLE IF NOT EXISTS trainers (
    id INTEGER PRIMARY KEY, name TEXT, email TEXT, phone TEXT, password_hash TEXT, photo_path TEXT,
    specialty TEXT, max_members INTEGER, status TEXT);

CREATE TABLE IF NOT EXISTS admins (
    id INTEGER PRIMARY KEY, name TEXT, email TEXT, phone TEXT, password_hash TEXT, photo_path TEXT,
    access_level TEXT);

CREATE TABLE IF NOT EXISTS membership_plans (
    id INTEGER PRIMARY KEY, plan_name TEXT, duration_months INTEGER, price REAL);

CREATE TABLE IF NOT EXISTS memberships (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), plan_id INTEGER REFERENCES membership_plans(id),
    start_date TEXT, end_date TEXT, status TEXT, frozen_until TEXT);

CREATE TABLE IF NOT EXISTS payments (
    id INTEGER PRIMARY KEY, membership_id INTEGER REFERENCES memberships(id), amount REAL, method TEXT,
    payment_date TEXT, status TEXT, transaction_id TEXT);

CREATE TABLE IF NOT EXISTS refunds (
    id INTEGER PRIMARY KEY, payment_id INTEGER REFERENCES payments(id), amount REAL, refund_date TEXT, status TEXT);

CREATE TABLE IF NOT EXISTS fitness_goals (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), goal_type TEXT, start_value REAL,
    target_value REAL, target_date TEXT, status TEXT, created_on TEXT, flagged INTEGER);

CREATE TABLE IF NOT EXISTS body_measurements (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), date TEXT, weight REAL);

CREATE TABLE IF NOT EXISTS exercises (
    id INTEGER PRIMARY KEY, name TEXT, type TEXT);

CREATE TABLE IF NOT EXISTS workout_logs (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), date TEXT, notes TEXT, total_volume REAL,
    calories_burned REAL, status TEXT);

CREATE TABLE IF NOT EXISTS workout_entries (
    workout_id INTEGER REFERENCES workout_logs(id), exercise_id INTEGER REFERENCES exercises(id), sets INTEGER,
    reps INTEGER, weight REAL, duration INTEGER, distance REAL);

CREATE TABLE IF NOT EXISTS foods (
    id INTEGER PRIMARY KEY, name TEXT, serving_size TEXT, calories REAL, protein REAL, carbs REAL, fat REAL);

CREATE TABLE IF NOT EXISTS meal_logs (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), date TEXT, meal_type TEXT, status TEXT);

CREATE TABLE IF NOT EXISTS meal_items (
    meal_id INTEGER REFERENCES meal_logs(id), food_id INTEGER REFERENCES foods(id), portion_size REAL);

CREATE TABLE IF NOT EXISTS trainer_assignments (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), trainer_id INTEGER REFERENCES trainers(id),
    start_date TEXT, end_date TEXT, reason TEXT);

CREATE TABLE IF NOT EXISTS training_plans (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), trainer_id INTEGER REFERENCES trainers(id),
    plan_type TEXT, start_date TEXT, end_date TEXT, status TEXT,
    daily_calorie_target REAL, protein_target REAL, carbs_target REAL, fat_target REAL);

CREATE TABLE IF NOT EXISTS plan_exercises (
    plan_id INTEGER REFERENCES training_plans(id), exercise_id INTEGER REFERENCES exercises(id), day_number INTEGER,
    sets INTEGER, reps INTEGER, rest_seconds INTEGER);

CREATE TABLE IF NOT EXISTS feedback (
    id INTEGER PRIMARY KEY, member_id INTEGER REFERENCES members(id), trainer_id INTEGER REFERENCES trainers(id),
    topic TEXT, feedback_type TEXT, message TEXT, sent_time TEXT, reply TEXT);

CREATE TABLE IF NOT EXISTS reports (
    id INTEGER PRIMARY KEY, admin_id INTEGER REFERENCES admins(id), report_type TEXT, start_date TEXT, end_date TEXT,
    plan_id INTEGER, trainer_id INTEGER, member_group TEXT, generated_on TEXT);

CREATE TABLE IF NOT EXISTS gym_areas (
    id INTEGER PRIMARY KEY, area_name TEXT, capacity INTEGER);

CREATE TABLE IF NOT EXISTS schedule_entries (
    id INTEGER PRIMARY KEY, area_id INTEGER REFERENCES gym_areas(id), trainer_id INTEGER NULL REFERENCES trainers(id),
    entry_type TEXT, date TEXT, start_time TEXT, end_time TEXT, capacity INTEGER, status TEXT);

CREATE TABLE IF NOT EXISTS attendance_records (
    id INTEGER PRIMARY KEY, user_id INTEGER, check_in_time TEXT, check_out_time TEXT NULL, visit_duration INTEGER);

CREATE TABLE IF NOT EXISTS notifications (
    id INTEGER PRIMARY KEY, user_id INTEGER, message TEXT, channel TEXT, sent_time TEXT, status TEXT,
    is_read INTEGER NOT NULL DEFAULT 0);
