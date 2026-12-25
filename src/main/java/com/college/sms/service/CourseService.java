package com.college.sms.service;

import com.college.sms.dao.CourseDAO;
import com.college.sms.dao.DepartmentDAO;
import com.college.sms.model.Course;
import com.college.sms.model.Department;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CourseService {

    private final CourseDAO courseDAO;
    private final DepartmentDAO departmentDAO;

    public CourseService(
            CourseDAO courseDAO,
            DepartmentDAO departmentDAO) {

        this.courseDAO = Objects.requireNonNull(courseDAO);
        this.departmentDAO = Objects.requireNonNull(departmentDAO);
    }

    public Course createCourse(Course course) {

        validateCourse(course);

        String code = course.getCourseCode().trim();

        if (courseDAO.existsByCourseCode(code)) {
            throw new IllegalStateException(
                    "Course code already exists"
            );
        }

        Department department = getValidDepartment(course);

        Course normalized = createNormalizedCourse(
                null, course, code, department
        );

        return courseDAO.save(normalized);
    }

    public Optional<Course> getCourseById(long courseId) {

        validateId(courseId);

        return courseDAO.findById(courseId);
    }

    public Optional<Course> getCourseByCode(String courseCode) {

        validateRequired(courseCode, "Course code");

        return courseDAO.findByCourseCode(courseCode.trim());
    }

    public List<Course> getAllCourses() {
        return courseDAO.findAll();
    }

    public List<Course> getCoursesByDepartment(long departmentId) {

        validateId(departmentId);

        departmentDAO.findById(departmentId)
                .orElseThrow(() -> new IllegalStateException(
                        "Department does not exist"
                ));

        return courseDAO.findByDepartment(departmentId);
    }

    public boolean updateCourse(Course course) {

        validateCourse(course);

        if (course.getCourseId() == null ||
                course.getCourseId() <= 0) {
            throw new IllegalArgumentException(
                    "Valid course ID is required"
            );
        }

        courseDAO.findById(course.getCourseId())
                .orElseThrow(() -> new IllegalStateException(
                        "Course does not exist"
                ));

        String code = course.getCourseCode().trim();

        Optional<Course> sameCode =
                courseDAO.findByCourseCode(code);

        if (sameCode.isPresent() &&
                !sameCode.get().getCourseId()
                        .equals(course.getCourseId())) {
            throw new IllegalStateException(
                    "Course code already belongs to another course"
            );
        }

        Department department = getValidDepartment(course);

        return courseDAO.update(
                createNormalizedCourse(
                        course.getCourseId(),
                        course,
                        code,
                        department
                )
        );
    }

    private void validateCourse(Course course) {

        if (course == null) {
            throw new IllegalArgumentException(
                    "Course cannot be null"
            );
        }

        validateRequired(course.getCourseCode(), "Course code");
        validateRequired(course.getCourseName(), "Course name");

        if (course.getCredit() <= 0) {
            throw new IllegalArgumentException(
                    "Course credit must be greater than zero"
            );
        }

        if (course.getDepartment() == null ||
                course.getCourseStatus() == null) {
            throw new IllegalArgumentException(
                    "Department and course status are required"
            );
        }
    }

    private Department getValidDepartment(Course course) {

        Long departmentId = course.getDepartment().getDepartmentId();

        if (departmentId == null || departmentId <= 0) {
            throw new IllegalArgumentException(
                    "Valid department ID is required"
            );
        }

        return departmentDAO.findById(departmentId)
                .orElseThrow(() -> new IllegalStateException(
                        "Department does not exist"
                ));
    }

    private Course createNormalizedCourse(
            Long courseId,
            Course course,
            String code,
            Department department) {

        return new Course(
                courseId,
                code,
                course.getCourseName().trim(),
                course.getDescription() == null
                        ? null : course.getDescription().trim(),
                course.getCredit(),
                department,
                course.getCourseStatus()
        );
    }

    private void validateRequired(String value, String field) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    field + " cannot be empty"
            );
        }
    }

    private void validateId(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid course ID");
        }
    }
}