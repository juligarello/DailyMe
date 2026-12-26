-- Base de datos - DailyMe v.1.13

CREATE TABLE IF NOT EXISTS goal (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    start_date TEXT NOT NULL,
    deadline TEXT NOT NULL,
    created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),

    CONSTRAINT chk_goal_title CHECK (length(title) <= 120),
    CONSTRAINT chk_goal_start_date CHECK (start_date IS date(start_date)),
    CONSTRAINT chk_goal_deadline CHECK (deadline IS date(deadline)),
    CONSTRAINT chk_goal_dates CHECK (deadline >= start_date)
);

CREATE TABLE IF NOT EXISTS task (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    goal_id INTEGER NULL,
    active INTEGER NOT NULL DEFAULT 1,
    created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),

    CONSTRAINT fk_task_goal FOREIGN KEY (goal_id) REFERENCES goal(id) ON DELETE SET NULL,
    CONSTRAINT chk_task_name CHECK (length(name) <= 120),
    CONSTRAINT chk_task_active CHECK (active IN (0, 1))
);

CREATE INDEX IF NOT EXISTS i_task_goal ON task (goal_id);

CREATE TABLE IF NOT EXISTS task_completion_log (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    task_id INTEGER NOT NULL,
    completed_on TEXT NOT NULL,

    CONSTRAINT fk_log_task FOREIGN KEY (task_id) REFERENCES task(id) ON DELETE CASCADE,
    CONSTRAINT uq_task_day UNIQUE (task_id, completed_on),
    CONSTRAINT chk_log_date CHECK (completed_on IS date(completed_on))
);

CREATE TABLE IF NOT EXISTS milestone (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT NULL,
    event_date TEXT NOT NULL,
    created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),

    CONSTRAINT chk_milestone_title CHECK (length(title) <= 120),
    CONSTRAINT chk_milestone_description CHECK (length(description) <= 500),
    CONSTRAINT chk_milestone_date CHECK (event_date IS date(event_date))
);

CREATE INDEX IF NOT EXISTS i_milestone_date ON milestone (event_date);
