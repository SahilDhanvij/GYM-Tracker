CREATE TABLE IF NOT EXISTS users (
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(255) NOT NULL UNIQUE,
    username        VARCHAR(100) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    strava_access_token   VARCHAR(512),
    strava_refresh_token  VARCHAR(512),
    strava_athlete_id     BIGINT,
    strava_token_expires_at TIMESTAMP,
    created_at      TIMESTAMP DEFAULT NOW(),
    updated_at      TIMESTAMP DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS workouts (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id),
    name            VARCHAR(255) NOT NULL,
    performed_at    TIMESTAMP NOT NULL,
    duration_minutes INT,
    created_at      TIMESTAMP DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_workouts_user ON workouts(user_id);

CREATE TABLE IF NOT EXISTS exercises (
    id              BIGSERIAL PRIMARY KEY,
    workout_id      BIGINT NOT NULL REFERENCES workouts(id) ON DELETE CASCADE,
    name            VARCHAR(255) NOT NULL,
    sets            INT NOT NULL,
    reps            INT NOT NULL,
    weight_kg       DECIMAL(6,2) NOT NULL,
    one_rm          DECIMAL(6,2),
    order_index     INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS strava_activities (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id),
    strava_id       BIGINT NOT NULL UNIQUE,
    activity_type   VARCHAR(50),
    name            VARCHAR(255),
    distance_meters DECIMAL(10,2),
    moving_time_seconds INT,
    average_speed   DECIMAL(6,2),
    average_heartrate DECIMAL(5,2),
    start_date      TIMESTAMP,
    created_at      TIMESTAMP DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_strava_user ON strava_activities(user_id);

CREATE TABLE IF NOT EXISTS hybrid_scores (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id),
    strength_score  DECIMAL(6,2) NOT NULL DEFAULT 0,
    endurance_score DECIMAL(6,2) NOT NULL DEFAULT 0,
    consistency_score DECIMAL(6,2) NOT NULL DEFAULT 0,
    total_score     DECIMAL(6,2) NOT NULL DEFAULT 0,
    scored_date     DATE NOT NULL,
    created_at      TIMESTAMP DEFAULT NOW(),
    UNIQUE(user_id, scored_date)
);

CREATE TABLE IF NOT EXISTS training_plans (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id),
    name            VARCHAR(255) NOT NULL,
    start_date      DATE,
    weeks           INT NOT NULL DEFAULT 1,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP DEFAULT NOW(),
    updated_at      TIMESTAMP DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS plan_days (
    id              BIGSERIAL PRIMARY KEY,
    plan_id         BIGINT NOT NULL REFERENCES training_plans(id) ON DELETE CASCADE,
    day_of_week     INT NOT NULL CHECK (day_of_week BETWEEN 0 AND 6),
    focus           VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS plan_exercises (
    id              BIGSERIAL PRIMARY KEY,
    plan_day_id     BIGINT NOT NULL REFERENCES plan_days(id) ON DELETE CASCADE,
    name            VARCHAR(255) NOT NULL,
    sets            INT,
    reps            INT,
    notes           VARCHAR(500),
    order_index     INT NOT NULL DEFAULT 0
);
