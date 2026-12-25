-- =====================================================
-- Student Management System - Schema (MySQL 8.0.16+)
-- Run this first, then data.sql.
-- Tables are created without IF NOT EXISTS on purpose: an older
-- table with different columns must not be silently reused.
-- =====================================================

CREATE DATABASE IF NOT EXISTS student_management_system
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE student_management_system;

CREATE TABLE departments (
    department_id   BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    department_code VARCHAR(20)  NOT NULL,
    department_name VARCHAR(100) NOT NULL,
    description     TEXT,
    office_location VARCHAR(100),
    CONSTRAINT uq_department_code UNIQUE (department_code)
) ENGINE=InnoDB;

CREATE TABLE addresses (
    address_id   BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    house_number VARCHAR(30)  NOT NULL,
    street       VARCHAR(150) NOT NULL,
    city         VARCHAR(100) NOT NULL,
    state        VARCHAR(100) NOT NULL,
    postal_code  VARCHAR(15)  NOT NULL,
    country      VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE semesters (
    semester_id     BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    semester_number INT         NOT NULL,
    academic_year   VARCHAR(20) NOT NULL,
    starting_date   DATE        NOT NULL,
    ending_date     DATE        NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'UPCOMING',
    -- 1 for the ACTIVE row, NULL otherwise: allows at most one ACTIVE semester
    active_marker   TINYINT GENERATED ALWAYS AS
                    (CASE WHEN status = 'ACTIVE' THEN 1 ELSE NULL END) VIRTUAL,
    CONSTRAINT uq_semester UNIQUE (semester_number, academic_year),
    CONSTRAINT uq_one_active_semester UNIQUE (active_marker),
    CONSTRAINT chk_semester_number CHECK (semester_number > 0),
    CONSTRAINT chk_semester_dates CHECK (ending_date >= starting_date),
    CONSTRAINT chk_semester_status CHECK (status IN ('UPCOMING', 'ACTIVE', 'COMPLETED'))
) ENGINE=InnoDB;

CREATE TABLE courses (
    course_id     BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    course_code   VARCHAR(20)  NOT NULL,
    course_name   VARCHAR(150) NOT NULL,
    description   TEXT,
    credit        INT          NOT NULL,
    department_id BIGINT       NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uq_course_code UNIQUE (course_code),
    CONSTRAINT chk_course_credit CHECK (credit > 0),
    CONSTRAINT chk_course_status CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT fk_course_department FOREIGN KEY (department_id)
        REFERENCES departments (department_id)
) ENGINE=InnoDB;

CREATE TABLE students (
    student_id          BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    registration_number VARCHAR(30)  NOT NULL,
    first_name          VARCHAR(100) NOT NULL,
    last_name           VARCHAR(100) NOT NULL,
    email               VARCHAR(150) NOT NULL,
    phone               VARCHAR(20)  NOT NULL,
    date_of_birth       DATE         NOT NULL,
    admission_date      DATE         NOT NULL,
    department_id       BIGINT       NOT NULL,
    address_id          BIGINT       NOT NULL,
    status              VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uq_student_registration UNIQUE (registration_number),
    CONSTRAINT uq_student_email UNIQUE (email),
    CONSTRAINT uq_student_address UNIQUE (address_id),
    CONSTRAINT chk_student_dates CHECK (date_of_birth <= admission_date),
    CONSTRAINT chk_student_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'GRADUATED', 'SUSPENDED')),
    CONSTRAINT fk_student_department FOREIGN KEY (department_id)
        REFERENCES departments (department_id),
    CONSTRAINT fk_student_address FOREIGN KEY (address_id)
        REFERENCES addresses (address_id)
) ENGINE=InnoDB;

CREATE TABLE teachers (
    teacher_id     BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    employee_code  VARCHAR(30)  NOT NULL,
    first_name     VARCHAR(100) NOT NULL,
    last_name      VARCHAR(100) NOT NULL,
    phone          VARCHAR(20)  NOT NULL,
    email          VARCHAR(150) NOT NULL,
    qualification  VARCHAR(150) NOT NULL,
    specialization VARCHAR(150) NOT NULL,
    joining_date   DATE         NOT NULL,
    department_id  BIGINT       NOT NULL,
    address_id     BIGINT       NOT NULL,
    status         VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uq_teacher_code UNIQUE (employee_code),
    CONSTRAINT uq_teacher_email UNIQUE (email),
    CONSTRAINT uq_teacher_address UNIQUE (address_id),
    CONSTRAINT chk_teacher_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'ON_LEAVE', 'RETIRED')),
    CONSTRAINT fk_teacher_department FOREIGN KEY (department_id)
        REFERENCES departments (department_id),
    CONSTRAINT fk_teacher_address FOREIGN KEY (address_id)
        REFERENCES addresses (address_id)
) ENGINE=InnoDB;

CREATE TABLE teaching_assignments (
    assignment_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    teacher_id    BIGINT      NOT NULL,
    course_id     BIGINT      NOT NULL,
    semester_id   BIGINT      NOT NULL,
    section       VARCHAR(20) NOT NULL,
    assigned_date DATE        NOT NULL,
    CONSTRAINT uq_teaching_assignment
        UNIQUE (teacher_id, course_id, semester_id, section),
    CONSTRAINT fk_assignment_teacher FOREIGN KEY (teacher_id)
        REFERENCES teachers (teacher_id),
    CONSTRAINT fk_assignment_course FOREIGN KEY (course_id)
        REFERENCES courses (course_id),
    CONSTRAINT fk_assignment_semester FOREIGN KEY (semester_id)
        REFERENCES semesters (semester_id)
) ENGINE=InnoDB;

CREATE TABLE enrollments (
    enrollment_id   BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    student_id      BIGINT      NOT NULL,
    course_id       BIGINT      NOT NULL,
    semester_id     BIGINT      NOT NULL,
    enrollment_date DATE        NOT NULL,
    section         VARCHAR(20) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uq_student_course_semester
        UNIQUE (student_id, course_id, semester_id),
    CONSTRAINT chk_enrollment_status
        CHECK (status IN ('ACTIVE', 'COMPLETED', 'DROPPED', 'CANCELLED')),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id)
        REFERENCES students (student_id),
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id)
        REFERENCES courses (course_id),
    CONSTRAINT fk_enrollment_semester FOREIGN KEY (semester_id)
        REFERENCES semesters (semester_id)
) ENGINE=InnoDB;

-- The foreign keys below deliberately have no ON UPDATE / ON DELETE action:
-- MySQL rejects referential actions on columns used in a CHECK (error 3823).
CREATE TABLE users (
    user_id       BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_name     VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    email         VARCHAR(150) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    create_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login    DATETIME     NULL,
    student_id    BIGINT       NULL,
    teacher_id    BIGINT       NULL,
    CONSTRAINT uq_user_name UNIQUE (user_name),
    CONSTRAINT uq_user_email UNIQUE (email),
    CONSTRAINT uq_user_student UNIQUE (student_id),
    CONSTRAINT uq_user_teacher UNIQUE (teacher_id),
    CONSTRAINT chk_user_role CHECK (
        (role = 'ADMIN' AND student_id IS NULL AND teacher_id IS NULL)
        OR (role = 'STUDENT' AND student_id IS NOT NULL AND teacher_id IS NULL)
        OR (role = 'TEACHER' AND teacher_id IS NOT NULL AND student_id IS NULL)
    ),
    CONSTRAINT chk_user_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'LOCKED')),
    CONSTRAINT fk_user_student FOREIGN KEY (student_id)
        REFERENCES students (student_id),
    CONSTRAINT fk_user_teacher FOREIGN KEY (teacher_id)
        REFERENCES teachers (teacher_id)
) ENGINE=InnoDB;
