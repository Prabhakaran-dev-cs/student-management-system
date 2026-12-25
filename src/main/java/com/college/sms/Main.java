
package com.college.sms;

import com.college.sms.dao.*;
import com.college.sms.dao.impl.*;
import com.college.sms.enums.*;
import com.college.sms.model.*;
import com.college.sms.service.*;

import com.college.sms.exception.DataAccessException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static DepartmentService departmentService;
    private static StudentService studentService;
    private static TeacherService teacherService;
    private static CourseService courseService;
    private static SemesterService semesterService;
    private static TeachingAssignmentService teachingAssignmentService;
    private static EnrollmentService enrollmentService;
    private static UserService userService;

    public static void main(String[] args) {

        initializeServices();

        System.out.println("======================================");
        System.out.println("       STUDENT MANAGEMENT SYSTEM");
        System.out.println("======================================");

        boolean running = true;

        try {
        while (running) {
            printMainMenu();

            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1 -> departmentMenu();
                    case 2 -> studentMenu();
                    case 3 -> teacherMenu();
                    case 4 -> courseMenu();
                    case 5 -> semesterMenu();
                    case 6 -> teachingAssignmentMenu();
                    case 7 -> enrollmentMenu();
                    case 8 -> userMenu();
                    case 0 -> {
                        running = false;
                        System.out.println("Exiting Student Management System...");
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Operation failed: " + e.getMessage());
            } catch (NoSuchElementException e) {
                throw e; // input stream closed
            } catch (DataAccessException e) {
                Throwable cause = e.getCause();
                System.out.println("Database error: " + e.getMessage()
                        + (cause == null ? "" : " - " + cause.getMessage()));
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Exiting...");
        }

        scanner.close();
    }

    // =====================================================
    // INITIALIZATION
    // =====================================================

    private static void initializeServices() {

        DepartmentDAO departmentDAO = new DepartmentDAOImpl();
        StudentDAO studentDAO = new StudentDAOImpl();
        TeacherDAO teacherDAO = new TeacherDAOImpl();
        CourseDAO courseDAO = new CourseDAOImpl();
        SemesterDAO semesterDAO = new SemesterDAOImpl();
        TeachingAssignmentDAO teachingAssignmentDAO =
                new TeachingAssignmentDAOImpl();
        EnrollmentDAO enrollmentDAO = new EnrollmentDAOImpl();
        UserDAO userDAO = new UserDAOImpl();

        departmentService = new DepartmentService(departmentDAO);

        studentService = new StudentService(
                studentDAO,
                departmentDAO
        );

        teacherService = new TeacherService(
                teacherDAO,
                departmentDAO
        );

        courseService = new CourseService(
                courseDAO,
                departmentDAO
        );

        semesterService = new SemesterService(semesterDAO);

        teachingAssignmentService = new TeachingAssignmentService(
                teachingAssignmentDAO,
                teacherDAO,
                courseDAO,
                semesterDAO
        );

        enrollmentService = new EnrollmentService(
                enrollmentDAO,
                studentDAO,
                courseDAO,
                semesterDAO
        );

        userService = new UserService(userDAO);
    }

    // =====================================================
    // MAIN MENU
    // =====================================================

    private static void printMainMenu() {

        System.out.println("\n--------------- MAIN MENU ---------------");
        System.out.println("1. Department Management");
        System.out.println("2. Student Management");
        System.out.println("3. Teacher Management");
        System.out.println("4. Course Management");
        System.out.println("5. Semester Management");
        System.out.println("6. Teaching Assignment Management");
        System.out.println("7. Enrollment Management");
        System.out.println("8. User Management");
        System.out.println("0. Exit");
        System.out.println("-----------------------------------------");
    }

    // =====================================================
    // DEPARTMENT
    // =====================================================

    private static void departmentMenu() {

        boolean back = false;

        while (!back) {
            System.out.println("\n----------- DEPARTMENT MENU -----------");
            System.out.println("1. Create Department");
            System.out.println("2. View All Departments");
            System.out.println("3. Find Department By ID");
            System.out.println("4. Find Department By Code");
            System.out.println("0. Back");

            switch (readInt("Choice: ")) {
                case 1 -> createDepartment();
                case 2 -> displayDepartments(
                        departmentService.getAllDepartments()
                );
                case 3 -> {
                    long id = readLong("Department ID: ");
                    departmentService.getDepartmentById(id)
                            .ifPresentOrElse(
                                    Main::displayDepartment,
                                    () -> System.out.println("Department not found.")
                            );
                }
                case 4 -> {
                    String code = readRequired("Department code: ");
                    departmentService.getDepartmentByCode(code)
                            .ifPresentOrElse(
                                    Main::displayDepartment,
                                    () -> System.out.println("Department not found.")
                            );
                }
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void createDepartment() {

        String code = readRequired("Department code: ");
        String name = readRequired("Department name: ");
        String description = readRequired("Description: ");
        String office = readRequired("Office location: ");

        Department department = new Department(
                code, name, description, office
        );

        Department saved = departmentService.createDepartment(department);

        System.out.println("Department created successfully.");
        displayDepartment(saved);
    }

    private static void displayDepartments(List<Department> departments) {

        if (departments.isEmpty()) {
            System.out.println("No departments found.");
            return;
        }

        departments.forEach(Main::displayDepartment);
    }

    private static void displayDepartment(Department department) {

        System.out.println("----------------------------------");
        System.out.println("Department ID   : " + department.getDepartmentId());
        System.out.println("Department Code : " + department.getDepartmentCode());
        System.out.println("Department Name : " + department.getDepartmentName());
        System.out.println("Description     : " + department.getDescription());
        System.out.println("Office Location : " + department.getOfficeLocation());
    }

    // =====================================================
    // STUDENT
    // =====================================================

    private static void studentMenu() {

        boolean back = false;

        while (!back) {
            System.out.println("\n------------- STUDENT MENU -------------");
            System.out.println("1. Register Student");
            System.out.println("2. View All Students");
            System.out.println("3. Find Student By ID");
            System.out.println("4. Find Student By Registration Number");
            System.out.println("5. View Students By Department");
            System.out.println("0. Back");

            switch (readInt("Choice: ")) {
                case 1 -> registerStudent();
                case 2 -> displayStudents(studentService.getAllStudents());
                case 3 -> {
                    long id = readLong("Student ID: ");
                    studentService.getStudentById(id)
                            .ifPresentOrElse(
                                    Main::displayStudent,
                                    () -> System.out.println("Student not found.")
                            );
                }
                case 4 -> {
                    String regNo = readRequired("Registration number: ");
                    studentService.getStudentByRegistrationNumber(regNo)
                            .ifPresentOrElse(
                                    Main::displayStudent,
                                    () -> System.out.println("Student not found.")
                            );
                }
                case 5 -> {
                    long departmentId = readLong("Department ID: ");
                    displayStudents(
                            studentService.getStudentsByDepartment(departmentId)
                    );
                }
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void registerStudent() {

        String registerNumber = readRequired("Registration number: ");
        String firstName = readRequired("First name: ");
        String lastName = readRequired("Last name: ");
        String mobile = readRequired("Mobile number: ");
        String email = readRequired("Email: ");

        LocalDate dob = readDate("Date of birth (YYYY-MM-DD): ");
        LocalDate admissionDate = readDate("Admission date (YYYY-MM-DD): ");

        long departmentId = readLong("Department ID: ");

        Department department = departmentService
                .getDepartmentById(departmentId)
                .orElseThrow(() ->
                        new IllegalStateException("Department not found.")
                );

        Address address = readAddress();

        StudentStatus status = readEnum(
                StudentStatus.class,
                "Student status"
        );

        Student student = new Student(
                registerNumber,
                firstName,
                lastName,
                mobile,
                email,
                dob,
                admissionDate,
                department,
                address,
                status
        );

        Student saved = studentService.registerStudent(student);

        System.out.println("Student registered successfully.");
        displayStudent(saved);
    }

    private static void displayStudents(List<Student> students) {

        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        students.forEach(Main::displayStudent);
    }

    private static void displayStudent(Student student) {

        System.out.println("----------------------------------");
        System.out.println("Student ID       : " + student.getStudentId());
        System.out.println("Registration No  : " + student.getRegistrationNumber());
        System.out.println("Name             : " + student.getFullName());
        System.out.println("Mobile           : " + student.getPhone());
        System.out.println("Email            : " + student.getEmail());
        System.out.println("Date of Birth    : " + student.getDateOfBirth());
        System.out.println("Admission Date   : " + student.getAdmissionDate());
        System.out.println("Department       : " +
                student.getDepartment().getDepartmentName());
        System.out.println("Status           : " + student.getStudentStatus());
        System.out.println("Address          : " +
                student.getAddress().getFullAddress());
    }

    // =====================================================
    // TEACHER
    // =====================================================

    private static void teacherMenu() {

        boolean back = false;

        while (!back) {
            System.out.println("\n------------- TEACHER MENU -------------");
            System.out.println("1. Register Teacher");
            System.out.println("2. View All Teachers");
            System.out.println("3. Find Teacher By ID");
            System.out.println("4. Find Teacher By Employee Code");
            System.out.println("5. View Teachers By Department");
            System.out.println("0. Back");

            switch (readInt("Choice: ")) {
                case 1 -> registerTeacher();
                case 2 -> displayTeachers(teacherService.getAllTeachers());
                case 3 -> {
                    long id = readLong("Teacher ID: ");
                    teacherService.getTeacherById(id)
                            .ifPresentOrElse(
                                    Main::displayTeacher,
                                    () -> System.out.println("Teacher not found.")
                            );
                }
                case 4 -> {
                    String code = readRequired("Employee code: ");
                    teacherService.getTeacherByEmployeeCode(code)
                            .ifPresentOrElse(
                                    Main::displayTeacher,
                                    () -> System.out.println("Teacher not found.")
                            );
                }
                case 5 -> {
                    long departmentId = readLong("Department ID: ");
                    displayTeachers(
                            teacherService.getTeachersByDepartment(departmentId)
                    );
                }
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void registerTeacher() {

        String employeeCode = readRequired("Employee code: ");
        String firstName = readRequired("First name: ");
        String lastName = readRequired("Last name: ");
        String phone = readRequired("Phone: ");
        String email = readRequired("Email: ");
        String qualification = readRequired("Qualification: ");
        String specialization = readRequired("Specialization: ");

        LocalDate joiningDate = readDate("Joining date (YYYY-MM-DD): ");

        long departmentId = readLong("Department ID: ");

        Department department = departmentService
                .getDepartmentById(departmentId)
                .orElseThrow(() ->
                        new IllegalStateException("Department not found.")
                );

        Address address = readAddress();

        TeacherStatus status = readEnum(
                TeacherStatus.class,
                "Teacher status"
        );

        Teacher teacher = new Teacher(
                employeeCode,
                firstName,
                lastName,
                phone,
                email,
                qualification,
                specialization,
                joiningDate,
                department,
                address,
                status
        );

        Teacher saved = teacherService.registerTeacher(teacher);

        System.out.println("Teacher registered successfully.");
        displayTeacher(saved);
    }

    private static void displayTeachers(List<Teacher> teachers) {

        if (teachers.isEmpty()) {
            System.out.println("No teachers found.");
            return;
        }

        teachers.forEach(Main::displayTeacher);
    }

    private static void displayTeacher(Teacher teacher) {

        System.out.println("----------------------------------");
        System.out.println("Teacher ID      : " + teacher.getTeacherId());
        System.out.println("Employee Code   : " + teacher.getEmployeeCode());
        System.out.println("Name            : " + teacher.getFullName());
        System.out.println("Phone           : " + teacher.getPhone());
        System.out.println("Email           : " + teacher.getEmail());
        System.out.println("Qualification   : " + teacher.getQualification());
        System.out.println("Specialization  : " + teacher.getSpecialization());
        System.out.println("Joining Date    : " + teacher.getJoiningDate());
        System.out.println("Department      : " +
                teacher.getDepartment().getDepartmentName());
        System.out.println("Status          : " + teacher.getTeacherStatus());
    }

    // =====================================================
    // COURSE
    // =====================================================

    private static void courseMenu() {

        boolean back = false;

        while (!back) {
            System.out.println("\n-------------- COURSE MENU --------------");
            System.out.println("1. Create Course");
            System.out.println("2. View All Courses");
            System.out.println("3. Find Course By ID");
            System.out.println("4. Find Course By Code");
            System.out.println("5. View Courses By Department");
            System.out.println("0. Back");

            switch (readInt("Choice: ")) {
                case 1 -> createCourse();
                case 2 -> displayCourses(courseService.getAllCourses());
                case 3 -> {
                    long id = readLong("Course ID: ");
                    courseService.getCourseById(id)
                            .ifPresentOrElse(
                                    Main::displayCourse,
                                    () -> System.out.println("Course not found.")
                            );
                }
                case 4 -> {
                    String code = readRequired("Course code: ");
                    courseService.getCourseByCode(code)
                            .ifPresentOrElse(
                                    Main::displayCourse,
                                    () -> System.out.println("Course not found.")
                            );
                }
                case 5 -> {
                    long departmentId = readLong("Department ID: ");
                    displayCourses(
                            courseService.getCoursesByDepartment(departmentId)
                    );
                }
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void createCourse() {

        String code = readRequired("Course code: ");
        String name = readRequired("Course name: ");
        String description = readRequired("Description: ");
        int credit = readInt("Credits: ");

        long departmentId = readLong("Department ID: ");

        Department department = departmentService
                .getDepartmentById(departmentId)
                .orElseThrow(() ->
                        new IllegalStateException("Department not found.")
                );

        CourseStatus status = readEnum(
                CourseStatus.class,
                "Course status"
        );

        Course course = new Course(
                code,
                name,
                description,
                credit,
                department,
                status
        );

        Course saved = courseService.createCourse(course);

        System.out.println("Course created successfully.");
        displayCourse(saved);
    }

    private static void displayCourses(List<Course> courses) {

        if (courses.isEmpty()) {
            System.out.println("No courses found.");
            return;
        }

        courses.forEach(Main::displayCourse);
    }

    private static void displayCourse(Course course) {

        System.out.println("----------------------------------");
        System.out.println("Course ID   : " + course.getCourseId());
        System.out.println("Course Code : " + course.getCourseCode());
        System.out.println("Course Name : " + course.getCourseName());
        System.out.println("Description : " + course.getDescription());
        System.out.println("Credits     : " + course.getCredit());
        System.out.println("Department  : " +
                course.getDepartment().getDepartmentName());
        System.out.println("Status      : " + course.getCourseStatus());
    }

    // =====================================================
    // SEMESTER
    // =====================================================

    private static void semesterMenu() {

        boolean back = false;

        while (!back) {
            System.out.println("\n------------- SEMESTER MENU -------------");
            System.out.println("1. Create Semester");
            System.out.println("2. View All Semesters");
            System.out.println("3. Find Semester By ID");
            System.out.println("4. View Semesters By Academic Year");
            System.out.println("5. View Active Semester");
            System.out.println("0. Back");

            switch (readInt("Choice: ")) {
                case 1 -> createSemester();
                case 2 -> displaySemesters(semesterService.getAllSemesters());
                case 3 -> {
                    long id = readLong("Semester ID: ");
                    semesterService.getSemesterById(id)
                            .ifPresentOrElse(
                                    Main::displaySemester,
                                    () -> System.out.println("Semester not found.")
                            );
                }
                case 4 -> {
                    String year = readRequired("Academic year: ");
                    displaySemesters(
                            semesterService.getSemestersByAcademicYear(year)
                    );
                }
                case 5 -> semesterService.getActiveSemester()
                        .ifPresentOrElse(
                                Main::displaySemester,
                                () -> System.out.println("No active semester found.")
                        );
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void createSemester() {

        int semesterNumber = readInt("Semester number: ");
        String academicYear = readRequired("Academic year: ");
        LocalDate startDate = readDate("Starting date (YYYY-MM-DD): ");
        LocalDate endDate = readDate("Ending date (YYYY-MM-DD): ");

        SemesterStatus status = readEnum(
                SemesterStatus.class,
                "Semester status"
        );

        Semester semester = new Semester(
                semesterNumber,
                academicYear,
                startDate,
                endDate,
                status
        );

        Semester saved = semesterService.createSemester(semester);

        System.out.println("Semester created successfully.");
        displaySemester(saved);
    }

    private static void displaySemesters(List<Semester> semesters) {

        if (semesters.isEmpty()) {
            System.out.println("No semesters found.");
            return;
        }

        semesters.forEach(Main::displaySemester);
    }

    private static void displaySemester(Semester semester) {

        System.out.println("----------------------------------");
        System.out.println("Semester ID     : " + semester.getSemesterId());
        System.out.println("Semester Number : " + semester.getSemesterNumber());
        System.out.println("Academic Year   : " + semester.getAcademicYear());
        System.out.println("Starting Date   : " + semester.getStartingDate());
        System.out.println("Ending Date     : " + semester.getEndingDate());
        System.out.println("Status          : " + semester.getSemesterStatus());
    }

    // =====================================================
    // TEACHING ASSIGNMENT
    // =====================================================

    private static void teachingAssignmentMenu() {

        boolean back = false;

        while (!back) {
            System.out.println("\n-------- TEACHING ASSIGNMENT MENU --------");
            System.out.println("1. Assign Teacher To Course");
            System.out.println("2. Find Assignment By ID");
            System.out.println("3. View Assignments By Teacher");
            System.out.println("4. View Assignments By Course");
            System.out.println("5. View Assignments By Semester");
            System.out.println("6. View Assignments By Teacher And Semester");
            System.out.println("0. Back");

            switch (readInt("Choice: ")) {
                case 1 -> assignTeacher();
                case 2 -> {
                    long id = readLong("Assignment ID: ");
                    teachingAssignmentService.getAssignmentById(id)
                            .ifPresentOrElse(
                                    Main::displayAssignment,
                                    () -> System.out.println("Assignment not found.")
                            );
                }
                case 3 -> {
                    long id = readLong("Teacher ID: ");
                    displayAssignments(
                            teachingAssignmentService.getAssignmentsByTeacher(id)
                    );
                }
                case 4 -> {
                    long id = readLong("Course ID: ");
                    displayAssignments(
                            teachingAssignmentService.getAssignmentsByCourse(id)
                    );
                }
                case 5 -> {
                    long id = readLong("Semester ID: ");
                    displayAssignments(
                            teachingAssignmentService.getAssignmentsBySemester(id)
                    );
                }
                case 6 -> {
                    long teacherId = readLong("Teacher ID: ");
                    long semesterId = readLong("Semester ID: ");

                    displayAssignments(
                            teachingAssignmentService
                                    .getAssignmentsByTeacherAndSemester(
                                            teacherId, semesterId
                                    )
                    );
                }
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void assignTeacher() {

        long teacherId = readLong("Teacher ID: ");
        long courseId = readLong("Course ID: ");
        long semesterId = readLong("Semester ID: ");
        String section = readRequired("Section: ");
        LocalDate assignedDate = readDate("Assigned date (YYYY-MM-DD): ");

        Teacher teacher = teacherService.getTeacherById(teacherId)
                .orElseThrow(() ->
                        new IllegalStateException("Teacher not found.")
                );

        Course course = courseService.getCourseById(courseId)
                .orElseThrow(() ->
                        new IllegalStateException("Course not found.")
                );

        Semester semester = semesterService.getSemesterById(semesterId)
                .orElseThrow(() ->
                        new IllegalStateException("Semester not found.")
                );

        TeachingAssignment assignment = new TeachingAssignment(
                teacher,
                course,
                semester,
                section,
                assignedDate
        );

        TeachingAssignment saved =
                teachingAssignmentService.assignTeacher(assignment);

        System.out.println("Teacher assigned successfully.");
        displayAssignment(saved);
    }

    private static void displayAssignments(
            List<TeachingAssignment> assignments) {

        if (assignments.isEmpty()) {
            System.out.println("No assignments found.");
            return;
        }

        assignments.forEach(Main::displayAssignment);
    }

    private static void displayAssignment(TeachingAssignment assignment) {

        System.out.println("----------------------------------");
        System.out.println("Assignment ID : " + assignment.getAssignmentId());
        System.out.println("Teacher       : " + assignment.getTeacher().getFullName());
        System.out.println("Course        : " + assignment.getCourse().getCourseName());
        System.out.println("Semester      : " + assignment.getSemester().getSemesterNumber());
        System.out.println("Section       : " + assignment.getSection());
        System.out.println("Assigned Date : " + assignment.getAssignedDate());
    }

    // =====================================================
    // ENROLLMENT
    // =====================================================

    private static void enrollmentMenu() {

        boolean back = false;

        while (!back) {
            System.out.println("\n------------- ENROLLMENT MENU -------------");
            System.out.println("1. Enroll Student");
            System.out.println("2. Find Enrollment By ID");
            System.out.println("3. View Enrollments By Student");
            System.out.println("4. View Enrollments By Course");
            System.out.println("5. View Enrollments By Semester");
            System.out.println("6. View Enrollments By Student And Semester");
            System.out.println("0. Back");

            switch (readInt("Choice: ")) {
                case 1 -> enrollStudent();
                case 2 -> {
                    long id = readLong("Enrollment ID: ");
                    enrollmentService.getEnrollmentById(id)
                            .ifPresentOrElse(
                                    Main::displayEnrollment,
                                    () -> System.out.println("Enrollment not found.")
                            );
                }
                case 3 -> {
                    long id = readLong("Student ID: ");
                    displayEnrollments(
                            enrollmentService.getEnrollmentsByStudent(id)
                    );
                }
                case 4 -> {
                    long id = readLong("Course ID: ");
                    displayEnrollments(
                            enrollmentService.getEnrollmentsByCourse(id)
                    );
                }
                case 5 -> {
                    long id = readLong("Semester ID: ");
                    displayEnrollments(
                            enrollmentService.getEnrollmentsBySemester(id)
                    );
                }
                case 6 -> {
                    long studentId = readLong("Student ID: ");
                    long semesterId = readLong("Semester ID: ");

                    displayEnrollments(
                            enrollmentService.getEnrollmentsByStudentAndSemester(
                                    studentId, semesterId
                            )
                    );
                }
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void enrollStudent() {

        long studentId = readLong("Student ID: ");
        long courseId = readLong("Course ID: ");
        long semesterId = readLong("Semester ID: ");

        LocalDate enrollmentDate = readDate(
                "Enrollment date (YYYY-MM-DD): "
        );

        String section = readRequired("Section: ");

        Student student = studentService.getStudentById(studentId)
                .orElseThrow(() ->
                        new IllegalStateException("Student not found.")
                );

        Course course = courseService.getCourseById(courseId)
                .orElseThrow(() ->
                        new IllegalStateException("Course not found.")
                );

        Semester semester = semesterService.getSemesterById(semesterId)
                .orElseThrow(() ->
                        new IllegalStateException("Semester not found.")
                );

        Enrollment enrollment = new Enrollment(
                student,
                course,
                semester,
                enrollmentDate,
                section,
                EnrollmentStatus.ACTIVE
        );

        Enrollment saved = enrollmentService.enrollStudent(enrollment);

        System.out.println("Student enrolled successfully.");
        displayEnrollment(saved);
    }

    private static void displayEnrollments(List<Enrollment> enrollments) {

        if (enrollments.isEmpty()) {
            System.out.println("No enrollments found.");
            return;
        }

        enrollments.forEach(Main::displayEnrollment);
    }

    private static void displayEnrollment(Enrollment enrollment) {

        System.out.println("----------------------------------");
        System.out.println("Enrollment ID : " + enrollment.getEnrollmentId());
        System.out.println("Student       : " + enrollment.getStudent().getFullName());
        System.out.println("Course        : " + enrollment.getCourse().getCourseName());
        System.out.println("Semester      : " + enrollment.getSemester().getSemesterNumber());
        System.out.println("Enrollment Date: " + enrollment.getEnrollmentDate());
        System.out.println("Section       : " + enrollment.getSection());
        System.out.println("Status        : " + enrollment.getEnrollmentStatus());
    }

    // =====================================================
    // USER
    // =====================================================

    private static void userMenu() {

        boolean back = false;

        while (!back) {
            System.out.println("\n--------------- USER MENU ---------------");
            System.out.println("1. Create User");
            System.out.println("2. View All Users");
            System.out.println("3. Find User By ID");
            System.out.println("4. Find User By Username");
            System.out.println("5. Find User By Email");
            System.out.println("6. Update Last Login");
            System.out.println("0. Back");

            switch (readInt("Choice: ")) {
                case 1 -> createUser();
                case 2 -> displayUsers(userService.getAllUsers());
                case 3 -> {
                    long id = readLong("User ID: ");
                    userService.getUserById(id)
                            .ifPresentOrElse(
                                    Main::displayUser,
                                    () -> System.out.println("User not found.")
                            );
                }
                case 4 -> {
                    String name = readRequired("Username: ");
                    userService.getUserByName(name)
                            .ifPresentOrElse(
                                    Main::displayUser,
                                    () -> System.out.println("User not found.")
                            );
                }
                case 5 -> {
                    String email = readRequired("Email: ");
                    userService.getUserByEmail(email)
                            .ifPresentOrElse(
                                    Main::displayUser,
                                    () -> System.out.println("User not found.")
                            );
                }
                case 6 -> {
                    long id = readLong("User ID: ");
                    boolean updated = userService.updateLastLogin(id);
                    System.out.println(
                            updated ? "Last login updated." :
                                    "Last login was not updated."
                    );
                }
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void createUser() {

        String username = readRequired("Username: ");

        // Store a securely generated password hash, never a plain-text password.
        String passwordHash = readRequired("Password hash: ");

        String email = readRequired("Email: ");

        UserRole role = readEnum(UserRole.class, "User role");

        Student student = null;
        Teacher teacher = null;

        if (role == UserRole.STUDENT) {

            long studentId = readLong("Associated student ID: ");

            student = studentService.getStudentById(studentId)
                    .orElseThrow(() ->
                            new IllegalStateException("Student not found.")
                    );

        } else if (role == UserRole.TEACHER) {

            long teacherId = readLong("Associated teacher ID: ");

            teacher = teacherService.getTeacherById(teacherId)
                    .orElseThrow(() ->
                            new IllegalStateException("Teacher not found.")
                    );
        }

        User user = new User(
                username,
                passwordHash,
                email,
                role,
                student,
                teacher
        );

        User saved = userService.createUser(user);

        System.out.println("User created successfully.");
        displayUser(saved);
    }

    private static void displayUsers(List<User> users) {

        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        users.forEach(Main::displayUser);
    }

    private static void displayUser(User user) {

        System.out.println("----------------------------------");
        System.out.println("User ID       : " + user.getUserId());
        System.out.println("Username      : " + user.getUserName());
        System.out.println("Email         : " + user.getEmail());
        System.out.println("Role          : " + user.getRole());
        System.out.println("Status        : " + user.getUserStatus());
        System.out.println("Created At    : " + user.getCreateAt());
        System.out.println("Last Login    : " + user.getLastLogin());

        if (user.getStudent() != null) {
            System.out.println("Student       : " +
                    user.getStudent().getFullName());
        }

        if (user.getTeacher() != null) {
            System.out.println("Teacher       : " +
                    user.getTeacher().getFullName());
        }
    }

    // =====================================================
    // INPUT HELPERS
    // =====================================================

    private static Address readAddress() {

        System.out.println("\nEnter address details:");

        String houseNumber = readRequired("House number: ");
        String street = readRequired("Street: ");
        String city = readRequired("City: ");
        String state = readRequired("State: ");
        String postalCode = readRequired("Postal code: ");
        String country = readRequired("Country: ");

        return new Address(
                houseNumber,
                street,
                city,
                state,
                postalCode,
                country
        );
    }

    private static String readRequired(String message) {

        while (true) {
            System.out.print(message);
            String value = scanner.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    private static int readInt(String message) {

        while (true) {
            try {
                return Integer.parseInt(readRequired(message));
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid integer.");
            }
        }
    }

    private static long readLong(String message) {

        while (true) {
            try {
                return Long.parseLong(readRequired(message));
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }
    }

    private static LocalDate readDate(String message) {

        while (true) {
            try {
                return LocalDate.parse(readRequired(message));
            } catch (DateTimeParseException e) {
                System.out.println(
                        "Invalid date. Use the format YYYY-MM-DD."
                );
            }
        }
    }

    private static <E extends Enum<E>> E readEnum(
            Class<E> enumType,
            String label) {

        E[] values = enumType.getEnumConstants();

        while (true) {
            System.out.println("\nAvailable " + label + " values:");

            for (E value : values) {
                System.out.println("- " + value.name());
            }

            String input = readRequired("Enter " + label + ": ");

            try {
                return Enum.valueOf(
                        enumType,
                        input.trim().toUpperCase(Locale.ROOT)
                );
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid value. Choose one from the list.");
            }
        }
    }
}
