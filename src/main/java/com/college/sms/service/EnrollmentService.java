package com.college.sms.service;

import com.college.sms.dao.CourseDAO;
import com.college.sms.dao.EnrollmentDAO;
import com.college.sms.dao.SemesterDAO;
import com.college.sms.dao.StudentDAO;

import com.college.sms.enums.CourseStatus;
import com.college.sms.enums.EnrollmentStatus;
import com.college.sms.enums.StudentStatus;

import com.college.sms.model.Course;
import com.college.sms.model.Enrollment;
import com.college.sms.model.Semester;
import com.college.sms.model.Student;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class EnrollmentService {

    private final EnrollmentDAO enrollmentDAO;
    private final StudentDAO studentDAO;
    private final CourseDAO courseDAO;
    private final SemesterDAO semesterDAO;

    public EnrollmentService(
            EnrollmentDAO enrollmentDAO,
            StudentDAO studentDAO,
            CourseDAO courseDAO,
            SemesterDAO semesterDAO) {

        this.enrollmentDAO = Objects.requireNonNull(enrollmentDAO);
        this.studentDAO = Objects.requireNonNull(studentDAO);
        this.courseDAO = Objects.requireNonNull(courseDAO);
        this.semesterDAO = Objects.requireNonNull(semesterDAO);
    }

    public Enrollment enrollStudent(Enrollment enrollment) {

        validateEnrollment(enrollment);

        Student student = getValidStudent(enrollment);
        Course course = getValidCourse(enrollment);
        Semester semester = getValidSemester(enrollment);

        if (student.getStudentStatus() != StudentStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active students can enroll"
            );
        }

        if (course.getCourseStatus() != CourseStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Cannot enroll in an inactive course"
            );
        }

        if (!semester.isEnrollmentOpen()) {
            throw new IllegalStateException(
                    "Enrollment is not open for this semester"
            );
        }

        if (enrollmentDAO.existsByStudentCourseSemester(
                student.getStudentId(),
                course.getCourseId(),
                semester.getSemesterId())) {

            throw new IllegalStateException(
                    "Student is already enrolled in this course for this semester"
            );
        }

        Enrollment normalized = new Enrollment(
                student,
                course,
                semester,
                enrollment.getEnrollmentDate(),
                enrollment.getSection().trim(),
                enrollment.getEnrollmentStatus()
        );

        return enrollmentDAO.save(normalized);
    }

    public Optional<Enrollment> getEnrollmentById(long enrollmentId) {

        validateId(enrollmentId);

        return enrollmentDAO.findById(enrollmentId);
    }

    public List<Enrollment> getEnrollmentsByStudent(long studentId) {

        validateId(studentId);

        studentDAO.findById(studentId)
                .orElseThrow(() -> new IllegalStateException(
                        "Student does not exist"
                ));

        return enrollmentDAO.findByStudent(studentId);
    }

    public List<Enrollment> getEnrollmentsByCourse(long courseId) {

        validateId(courseId);

        courseDAO.findById(courseId)
                .orElseThrow(() -> new IllegalStateException(
                        "Course does not exist"
                ));

        return enrollmentDAO.findByCourse(courseId);
    }

    public List<Enrollment> getEnrollmentsBySemester(long semesterId) {

        validateId(semesterId);

        semesterDAO.findById(semesterId)
                .orElseThrow(() -> new IllegalStateException(
                        "Semester does not exist"
                ));

        return enrollmentDAO.findBySemester(semesterId);
    }

    public List<Enrollment> getEnrollmentsByStudentAndSemester(
            long studentId,
            long semesterId) {

        validateId(studentId);
        validateId(semesterId);

        studentDAO.findById(studentId)
                .orElseThrow(() -> new IllegalStateException(
                        "Student does not exist"
                ));

        semesterDAO.findById(semesterId)
                .orElseThrow(() -> new IllegalStateException(
                        "Semester does not exist"
                ));

        return enrollmentDAO.findByStudentAndSemester(
                studentId, semesterId
        );
    }

    private Student getValidStudent(Enrollment enrollment) {

        if (enrollment.getStudent() == null ||
                enrollment.getStudent().getStudentId() == null) {
            throw new IllegalArgumentException(
                    "Valid student is required"
            );
        }

        return studentDAO.findById(
                enrollment.getStudent().getStudentId()
        ).orElseThrow(() -> new IllegalStateException(
                "Student does not exist"
        ));
    }

    private Course getValidCourse(Enrollment enrollment) {

        if (enrollment.getCourse() == null ||
                enrollment.getCourse().getCourseId() == null) {
            throw new IllegalArgumentException(
                    "Valid course is required"
            );
        }

        return courseDAO.findById(
                enrollment.getCourse().getCourseId()
        ).orElseThrow(() -> new IllegalStateException(
                "Course does not exist"
        ));
    }

    private Semester getValidSemester(Enrollment enrollment) {

        if (enrollment.getSemester() == null ||
                enrollment.getSemester().getSemesterId() == null) {
            throw new IllegalArgumentException(
                    "Valid semester is required"
            );
        }

        return semesterDAO.findById(
                enrollment.getSemester().getSemesterId()
        ).orElseThrow(() -> new IllegalStateException(
                "Semester does not exist"
        ));
    }

    private void validateEnrollment(Enrollment enrollment) {

        if (enrollment == null) {
            throw new IllegalArgumentException(
                    "Enrollment cannot be null"
            );
        }

        if (enrollment.getStudent() == null ||
                enrollment.getCourse() == null ||
                enrollment.getSemester() == null) {
            throw new IllegalArgumentException(
                    "Student, course and semester are required"
            );
        }

        if (enrollment.getEnrollmentDate() == null) {
            throw new IllegalArgumentException(
                    "Enrollment date is required"
            );
        }

        if (enrollment.getEnrollmentDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Enrollment date cannot be in the future"
            );
        }

        if (enrollment.getSection() == null ||
                enrollment.getSection().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Section cannot be empty"
            );
        }

        if (enrollment.getEnrollmentStatus() != EnrollmentStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "New enrollment must have ACTIVE status"
            );
        }
    }

    private void validateId(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }
    }
}