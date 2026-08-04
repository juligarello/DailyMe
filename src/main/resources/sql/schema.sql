-- Base de datos - DailyMe


CREATE DATABASE IF NOT EXISTS dailyme
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE dailyme;

CREATE TABLE IF NOT EXISTS goal (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    start_date DATE NOT NULL,
    deadline DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_goal_dates CHECK (deadline >= start_date)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    goal_id BIGINT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_task_goal FOREIGN KEY (goal_id) REFERENCES goal(id) ON DELETE SET NULL,
    INDEX i_task_goal (goal_id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS task_completion_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    completed_on DATE NOT NULL,

    CONSTRAINT fk_log_task FOREIGN KEY (task_id) REFERENCES task(id) ON DELETE CASCADE,
    CONSTRAINT uq_task_day UNIQUE (task_id, completed_on)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS milestone (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    description VARCHAR(500) NULL,
    event_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    INDEX i_milestone_date (event_date)
) ENGINE = InnoDB;

-- CREATE INDEX i_log_task_date ON task_completion_log (task_id, completed_on);
