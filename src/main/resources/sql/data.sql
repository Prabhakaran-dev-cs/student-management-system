-- =====================================================
-- Student Management System - Sample data
-- Run once, after schema.sql, on empty tables.
-- password_hash = PBKDF2-SHA256 of the demo password Password@123
-- (format: pbkdf2_sha256$iterations$salt$hex). The app has no login
-- screen and never verifies these; they are placeholders for testing.
-- =====================================================

USE student_management_system;

START TRANSACTION;

INSERT INTO departments
    (department_id, department_code, department_name, description, office_location)
VALUES
    (1, 'CSE', 'Computer Science and Engineering', 'Computing and software engineering', 'Block A'),
    (2, 'ECE', 'Electronics and Communication Engineering', 'Electronics and communication systems', 'Block B'),
    (3, 'MECH', 'Mechanical Engineering', 'Design, thermal and manufacturing engineering', 'Block C'),
    (4, 'CIVIL', 'Civil Engineering', 'Structures, transport and environment', 'Block D');

INSERT INTO addresses
    (address_id, house_number, street, city, state, postal_code, country)
VALUES
    (1, '12A', 'Second Avenue, Anna Nagar', 'Chennai', 'Tamil Nadu', '600040', 'India'),
    (2, '45', 'Gandhi Street', 'Chennai', 'Tamil Nadu', '600001', 'India'),
    (3, '21B', 'DB Road, RS Puram', 'Coimbatore', 'Tamil Nadu', '641002', 'India'),
    (4, '8', 'Velachery Main Road', 'Chennai', 'Tamil Nadu', '600042', 'India'),
    (5, '16', 'Race Course Road', 'Coimbatore', 'Tamil Nadu', '641018', 'India'),
    (6, '3', 'North Veli Street', 'Madurai', 'Tamil Nadu', '625001', 'India'),
    (7, '27', 'Thillai Nagar Main Road', 'Tiruchirappalli', 'Tamil Nadu', '620018', 'India'),
    (8, '5', 'Omalur Main Road', 'Salem', 'Tamil Nadu', '636004', 'India'),
    (9, '9', 'Lake View Road', 'Chennai', 'Tamil Nadu', '600033', 'India'),
    (10, '14', 'Avinashi Road', 'Coimbatore', 'Tamil Nadu', '641037', 'India'),
    (11, '31', 'KK Nagar East', 'Madurai', 'Tamil Nadu', '625020', 'India'),
    (12, '72', 'Sardar Patel Road', 'Chennai', 'Tamil Nadu', '600020', 'India'),
    (13, '10', 'Cross Cut Road', 'Coimbatore', 'Tamil Nadu', '641012', 'India');

INSERT INTO semesters
    (semester_id, semester_number, academic_year, starting_date, ending_date, status)
VALUES
    (1, 2, '2025-2026', '2025-12-01', '2026-04-30', 'COMPLETED'),
    (2, 3, '2026-2027', '2026-07-01', '2027-01-15', 'ACTIVE'),
    (3, 4, '2026-2027', '2027-02-01', '2027-06-15', 'UPCOMING');

INSERT INTO courses
    (course_id, course_code, course_name, description, credit, department_id, status)
VALUES
    (1, 'CS301', 'Data Structures', 'Fundamental data structures and algorithms', 4, 1, 'ACTIVE'),
    (2, 'CS302', 'Database Management Systems', 'Relational design and SQL', 4, 1, 'ACTIVE'),
    (3, 'CS401', 'Operating Systems', 'Processes, memory and file systems', 4, 1, 'ACTIVE'),
    (4, 'CS402', 'Java Programming', 'Object oriented programming with Java', 3, 1, 'ACTIVE'),
    (5, 'EC301', 'Digital Electronics', 'Digital logic and circuits', 4, 2, 'ACTIVE'),
    (6, 'ME301', 'Thermodynamics', 'Laws of thermodynamics and applications', 3, 3, 'ACTIVE'),
    (7, 'CE301', 'Surveying', 'Land surveying methods', 3, 4, 'ACTIVE'),
    (8, 'CS209', 'Legacy Web Technologies', 'Retired elective', 2, 1, 'INACTIVE');

INSERT INTO students
    (student_id, registration_number, first_name, last_name, email, phone, date_of_birth, admission_date, department_id, address_id, status)
VALUES
    (1, 'CSE2025001', 'Arun', 'Kumar', 'arun.kumar@example.com', '9876543210', '2007-04-15', '2025-07-01', 1, 1, 'ACTIVE'),
    (2, 'CSE2025002', 'Priya', 'Sharma', 'priya.sharma@example.com', '9876543211', '2007-08-20', '2025-07-01', 1, 2, 'ACTIVE'),
    (3, 'ECE2025001', 'Rahul', 'Raj', 'rahul.raj@example.com', '9876543212', '2007-02-10', '2025-07-01', 2, 3, 'ACTIVE'),
    (4, 'MECH2025001', 'Karthik', 'Selvam', 'karthik.selvam@example.com', '9876543213', '2006-11-05', '2025-07-01', 3, 4, 'ACTIVE'),
    (5, 'CIVIL2025001', 'Divya', 'Lakshmi', 'divya.lakshmi@example.com', '9876543214', '2007-01-25', '2025-07-01', 4, 5, 'ACTIVE'),
    (6, 'CSE2025003', 'Mohammed', 'Irfan', 'mohammed.irfan@example.com', '9876543215', '2007-06-30', '2025-07-01', 1, 6, 'SUSPENDED'),
    (7, 'CSE2022001', 'Sneha', 'Iyer', 'sneha.iyer@example.com', '9876543216', '2004-03-12', '2022-07-01', 1, 7, 'GRADUATED'),
    (8, 'ECE2025002', 'Vikram', 'Nair', 'vikram.nair@example.com', '9876543217', '2007-09-18', '2025-07-01', 2, 8, 'INACTIVE');

INSERT INTO teachers
    (teacher_id, employee_code, first_name, last_name, phone, email, qualification, specialization, joining_date, department_id, address_id, status)
VALUES
    (1, 'TCH001', 'Ramesh', 'Kumar', '9876500001', 'ramesh.kumar@example.com', 'M.Tech', 'Software Engineering', '2020-06-01', 1, 9, 'ACTIVE'),
    (2, 'TCH002', 'Meena', 'Devi', '9876500002', 'meena.devi@example.com', 'Ph.D', 'Database Systems', '2019-07-15', 1, 10, 'ACTIVE'),
    (3, 'TCH003', 'Suresh', 'Babu', '9876500003', 'suresh.babu@example.com', 'M.E', 'VLSI Design', '2018-01-08', 2, 11, 'ACTIVE'),
    (4, 'TCH004', 'Anitha', 'Rajan', '9876500004', 'anitha.rajan@example.com', 'Ph.D', 'Thermal Engineering', '2017-08-21', 3, 12, 'ON_LEAVE'),
    (5, 'TCH005', 'Joseph', 'Mathew', '9876500005', 'joseph.mathew@example.com', 'M.E', 'Structural Engineering', '2010-06-14', 4, 13, 'RETIRED');

INSERT INTO teaching_assignments
    (assignment_id, teacher_id, course_id, semester_id, section, assigned_date)
VALUES
    (1, 2, 2, 1, 'A', '2025-11-20'),
    (2, 1, 1, 2, 'A', '2026-06-20'),
    (3, 1, 4, 2, 'A', '2026-06-20'),
    (4, 2, 2, 2, 'A', '2026-06-21'),
    (5, 2, 2, 2, 'B', '2026-06-21'),
    (6, 3, 5, 2, 'A', '2026-06-22'),
    (7, 1, 3, 3, 'A', '2026-12-15');

INSERT INTO enrollments
    (enrollment_id, student_id, course_id, semester_id, enrollment_date, section, status)
VALUES
    (1, 7, 2, 1, '2025-11-25', 'A', 'COMPLETED'),
    (2, 1, 1, 2, '2026-06-25', 'A', 'ACTIVE'),
    (3, 1, 2, 2, '2026-06-25', 'A', 'ACTIVE'),
    (4, 2, 1, 2, '2026-06-26', 'A', 'ACTIVE'),
    (5, 2, 4, 2, '2026-06-26', 'A', 'DROPPED'),
    (6, 3, 5, 2, '2026-06-27', 'A', 'ACTIVE'),
    (7, 4, 6, 2, '2026-06-27', 'A', 'CANCELLED'),
    (8, 1, 3, 3, '2026-12-20', 'A', 'ACTIVE'),
    (9, 2, 3, 3, '2026-12-20', 'A', 'ACTIVE');

INSERT INTO users
    (user_id, user_name, password_hash, email, role, status, create_at, last_login, student_id, teacher_id)
VALUES
    (1, 'admin', 'pbkdf2_sha256$210000$demo-salt-admin$97d038846c78814d8e999ac98823a1b9196a4083978e0268785760116bc58485', 'admin@example.com', 'ADMIN', 'ACTIVE', '2026-07-01 09:00:00', NULL, NULL, NULL),
    (2, 'arun', 'pbkdf2_sha256$210000$demo-salt-arun$a2e00bf617600379545b7e76341acb249694289d1ddc2cbb9d153461f56686d9', 'arun.kumar@example.com', 'STUDENT', 'ACTIVE', '2026-07-01 09:00:00', NULL, 1, NULL),
    (3, 'priya', 'pbkdf2_sha256$210000$demo-salt-priya$602909311b34621ea6405aa4429f5eedfd7d0e17bb2eed383c2a49d4da700491', 'priya.sharma@example.com', 'STUDENT', 'ACTIVE', '2026-07-01 09:00:00', NULL, 2, NULL),
    (4, 'irfan', 'pbkdf2_sha256$210000$demo-salt-irfan$1520185841031c14539065cebefbafd70c4968bb2f4d31bc022222149f2f1ed9', 'mohammed.irfan@example.com', 'STUDENT', 'LOCKED', '2026-07-01 09:00:00', NULL, 6, NULL),
    (5, 'sneha', 'pbkdf2_sha256$210000$demo-salt-sneha$46e0c14c796f5936340e084cd1a9eb6d0067a570c2ee7db0f3d1537872bcdff0', 'sneha.iyer@example.com', 'STUDENT', 'INACTIVE', '2026-07-01 09:00:00', NULL, 7, NULL),
    (6, 'ramesh', 'pbkdf2_sha256$210000$demo-salt-ramesh$4127a6337edb9a656c3c3bad2620865a27e121a0ed0892ec2b8852cbb3938a16', 'ramesh.kumar@example.com', 'TEACHER', 'ACTIVE', '2026-07-01 09:00:00', NULL, NULL, 1),
    (7, 'meena', 'pbkdf2_sha256$210000$demo-salt-meena$3f984c8ff24859dad080178ad7fcf783e61d5672927fe15eaa0d2ce4e016b152', 'meena.devi@example.com', 'TEACHER', 'ACTIVE', '2026-07-01 09:00:00', NULL, NULL, 2);

COMMIT;
