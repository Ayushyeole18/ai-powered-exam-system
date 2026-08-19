-- =====================================================================
-- AI-Powered Online Examination System
-- Database Schema (MySQL 8.0+)
-- =====================================================================

DROP DATABASE IF EXISTS exam_system;
CREATE DATABASE exam_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE exam_system;

-- ---------------------------------------------------------------------
-- USERS: both Admins and Students. Passwords are stored as a salted
-- SHA-256 hash -- see com.examsystem.util.PasswordUtil for details.
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id        INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password_hash  VARCHAR(256) NOT NULL,
    salt           VARCHAR(64)  NOT NULL,
    full_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(100),
    role           ENUM('ADMIN', 'STUDENT') NOT NULL DEFAULT 'STUDENT',
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- EXAMS: created/configured by an Admin. positive_marks / negative_marks
-- define the scoring scheme applied uniformly to every question in the
-- exam (e.g. +2 / -0.5), which is what the "negative-marking engine"
-- reads at grading time.
-- ---------------------------------------------------------------------
CREATE TABLE exams (
    exam_id           INT AUTO_INCREMENT PRIMARY KEY,
    title             VARCHAR(150) NOT NULL,
    subject           VARCHAR(100) NOT NULL,
    duration_minutes  INT NOT NULL,
    positive_marks    DECIMAL(5,2) NOT NULL DEFAULT 1.00,
    negative_marks    DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    is_active         BOOLEAN DEFAULT TRUE,
    created_by        INT NOT NULL,
    created_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_exam_creator FOREIGN KEY (created_by) REFERENCES users(user_id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- QUESTIONS: MCQ bank mapped to a single exam.
-- ---------------------------------------------------------------------
CREATE TABLE questions (
    question_id     INT AUTO_INCREMENT PRIMARY KEY,
    exam_id         INT NOT NULL,
    question_text   TEXT NOT NULL,
    option_a        VARCHAR(255) NOT NULL,
    option_b        VARCHAR(255) NOT NULL,
    option_c        VARCHAR(255) NOT NULL,
    option_d        VARCHAR(255) NOT NULL,
    correct_option  CHAR(1) NOT NULL,
    CONSTRAINT chk_correct_option CHECK (correct_option IN ('A','B','C','D')),
    CONSTRAINT fk_question_exam FOREIGN KEY (exam_id) REFERENCES exams(exam_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- RESULTS: one row per student attempt. Stores enough detail to
-- reconstruct the score breakdown and to feed the AI insight engine.
-- ---------------------------------------------------------------------
CREATE TABLE results (
    result_id           INT AUTO_INCREMENT PRIMARY KEY,
    exam_id              INT NOT NULL,
    student_id           INT NOT NULL,
    total_questions       INT NOT NULL,
    correct_answers       INT NOT NULL,
    wrong_answers         INT NOT NULL,
    unattempted           INT NOT NULL,
    score                 DECIMAL(6,2) NOT NULL,
    max_score              DECIMAL(6,2) NOT NULL,
    tab_switch_count       INT DEFAULT 0,
    auto_submitted         BOOLEAN DEFAULT FALSE,
    time_taken_seconds     INT,
    submitted_at            TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_result_exam FOREIGN KEY (exam_id) REFERENCES exams(exam_id),
    CONSTRAINT fk_result_student FOREIGN KEY (student_id) REFERENCES users(user_id)
) ENGINE=InnoDB;

CREATE INDEX idx_results_student ON results(student_id);
CREATE INDEX idx_results_exam ON results(exam_id);
CREATE INDEX idx_questions_exam ON questions(exam_id);

-- ---------------------------------------------------------------------
-- Seed data: one admin account so you can log in immediately.
--   username: admin
--   password: Admin@123
-- The hash/salt pair below was generated with PasswordUtil for that
-- exact password -- change the password after first login (or run
-- `java -cp target/classes com.examsystem.util.PasswordUtil <newpw>`
-- to print a fresh salt+hash pair and UPDATE this row yourself).
-- ---------------------------------------------------------------------
INSERT INTO users (username, password_hash, salt, full_name, email, role) VALUES
('admin', 'MVDs1y1XVcPCS25MfYcqGFp4QTX9EbLGewXHKiF1uWA=', 'euCgSmJ+8LR82c3pRhQiYg==', 'Administrator', 'admin@example.com', 'ADMIN');
