package com.college.sms.service;

import com.college.sms.dao.CourseDAO;
import com.college.sms.dao.SemesterDAO;
import com.college.sms.dao.TeacherDAO;
import com.college.sms.dao.TeachingAssignmentDAO;
import com.college.sms.enums.CourseStatus;
import com.college.sms.enums.SemesterStatus;
import com.college.sms.enums.TeacherStatus;

import com.college.sms.model.Course;
import com.college.sms.model.Semester;
import com.college.sms.model.Teacher;
import com.college.sms.model.TeachingAssignment;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TeachingAssignmentService {

    private final TeachingAssignmentDAO assignmentDAO;
    private final TeacherDAO teacherDAO;
    private final CourseDAO courseDAO;
    private final SemesterDAO semesterDAO;

    public TeachingAssignmentService(
            TeachingAssignmentDAO assignmentDAO,
            TeacherDAO teacherDAO,
            CourseDAO courseDAO,
            SemesterDAO semesterDAO) {

        this.assignmentDAO = Objects.requireNonNull(assignmentDAO);
        this.teacherDAO = Objects.requireNonNull(teacherDAO);
        this.courseDAO = Objects.requireNonNull(courseDAO);
        this.semesterDAO = Objects.requireNonNull(semesterDAO);
    }

    public TeachingAssignment assignTeacher(
            TeachingAssignment assignment) {

        validateAssignment(assignment);

        Teacher teacher = getValidTeacher(assignment);
        Course course = getValidCourse(assignment);
        Semester semester = getValidSemester(assignment);

        if (teacher.getTeacherStatus() != TeacherStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active teachers can be assigned"
            );
        }
        if (course.getCourseStatus() != CourseStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Cannot assign an inactive course"
            );
        }
        if (semester.getSemesterStatus() == SemesterStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Cannot assign to a completed semester"
            );
        }

        String section = assignment.getSection().trim();

        if (assignmentDAO.existsByTeacherCourseSemesterAndSection(
                teacher.getTeacherId(),
                course.getCourseId(),
                semester.getSemesterId(),
                section)) {

            throw new IllegalStateException(
                    "This teaching assignment already exists"
            );
        }

        TeachingAssignment normalized = new TeachingAssignment(
                teacher,
                course,
                semester,
                section,
                assignment.getAssignedDate()
        );

        return assignmentDAO.save(normalized);
    }

    public Optional<TeachingAssignment> getAssignmentById(
            long assignmentId) {

        validateId(assignmentId);

        return assignmentDAO.findById(assignmentId);
    }

    public List<TeachingAssignment> getAssignmentsByTeacher(
            long teacherId) {

        validateId(teacherId);

        teacherDAO.findById(teacherId)
                .orElseThrow(() -> new IllegalStateException(
                        "Teacher does not exist"
                ));

        return assignmentDAO.findByTeacher(teacherId);
    }

    public List<TeachingAssignment> getAssignmentsByCourse(
            long courseId) {

        validateId(courseId);

        courseDAO.findById(courseId)
                .orElseThrow(() -> new IllegalStateException(
                        "Course does not exist"
                ));

        return assignmentDAO.findByCourse(courseId);
    }

    public List<TeachingAssignment> getAssignmentsBySemester(
            long semesterId) {

        validateId(semesterId);

        semesterDAO.findById(semesterId)
                .orElseThrow(() -> new IllegalStateException(
                        "Semester does not exist"
                ));

        return assignmentDAO.findBySemester(semesterId);
    }

    public List<TeachingAssignment> getAssignmentsByTeacherAndSemester(
            long teacherId,
            long semesterId) {

        validateId(teacherId);
        validateId(semesterId);

        teacherDAO.findById(teacherId)
                .orElseThrow(() -> new IllegalStateException(
                        "Teacher does not exist"
                ));

        semesterDAO.findById(semesterId)
                .orElseThrow(() -> new IllegalStateException(
                        "Semester does not exist"
                ));

        return assignmentDAO.findByTeacherAndSemester(
                teacherId, semesterId
        );
    }

    private Teacher getValidTeacher(TeachingAssignment assignment) {

        if (assignment.getTeacher() == null ||
                assignment.getTeacher().getTeacherId() == null) {
            throw new IllegalArgumentException(
                    "Valid teacher is required"
            );
        }

        return teacherDAO.findById(
                assignment.getTeacher().getTeacherId()
        ).orElseThrow(() -> new IllegalStateException(
                "Teacher does not exist"
        ));
    }

    private Course getValidCourse(TeachingAssignment assignment) {

        if (assignment.getCourse() == null ||
                assignment.getCourse().getCourseId() == null) {
            throw new IllegalArgumentException(
                    "Valid course is required"
            );
        }

        return courseDAO.findById(
                assignment.getCourse().getCourseId()
        ).orElseThrow(() -> new IllegalStateException(
                "Course does not exist"
        ));
    }

    private Semester getValidSemester(TeachingAssignment assignment) {

        if (assignment.getSemester() == null ||
                assignment.getSemester().getSemesterId() == null) {
            throw new IllegalArgumentException(
                    "Valid semester is required"
            );
        }

        return semesterDAO.findById(
                assignment.getSemester().getSemesterId()
        ).orElseThrow(() -> new IllegalStateException(
                "Semester does not exist"
        ));
    }

    private void validateAssignment(TeachingAssignment assignment) {

        if (assignment == null) {
            throw new IllegalArgumentException(
                    "Teaching assignment cannot be null"
            );
        }

        if (assignment.getTeacher() == null ||
                assignment.getCourse() == null ||
                assignment.getSemester() == null) {
            throw new IllegalArgumentException(
                    "Teacher, course and semester are required"
            );
        }

        if (assignment.getSection() == null ||
                assignment.getSection().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Section cannot be empty"
            );
        }

        if (assignment.getAssignedDate() == null) {
            throw new IllegalArgumentException(
                    "Assignment date is required"
            );
        }

        if (assignment.getAssignedDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Assignment date cannot be in the future"
            );
        }
    }

    private void validateId(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }
    }
}