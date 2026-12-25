package com.college.sms.dao.impl;

import com.college.sms.dao.CourseDAO;
import com.college.sms.enums.CourseStatus;
import com.college.sms.exception.DataAccessException;
import com.college.sms.model.Course;
import com.college.sms.model.Department;
import com.college.sms.util.DBConnection;

import java.sql.*;
import java.util.*;

public class CourseDAOImpl implements CourseDAO {

    private static final String SELECT_BASE = """
        SELECT c.*, d.department_code, d.department_name,
               d.description AS department_description,
               d.office_location
        FROM courses c
        JOIN departments d ON c.department_id = d.department_id
        """;

    @Override
    public Course save(Course course) {

        String sql = """
            INSERT INTO courses
            (course_code, course_name, description, credit,
             department_id, status)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getCourseName());
            ps.setString(3, course.getDescription());
            ps.setInt(4, course.getCredit());
            ps.setLong(5, course.getDepartment().getDepartmentId());
            ps.setString(6, course.getCourseStatus().name());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new SQLException("Course ID not generated");
                }

                return new Course(
                        rs.getLong(1),
                        course.getCourseCode(),
                        course.getCourseName(),
                        course.getDescription(),
                        course.getCredit(),
                        course.getDepartment(),
                        course.getCourseStatus()
                );
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to save course", e);
        }
    }

    @Override
    public Optional<Course> findById(long courseId) {
        return findOne(SELECT_BASE + " WHERE c.course_id=?", courseId);
    }

    @Override
    public Optional<Course> findByCourseCode(String courseCode) {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     SELECT_BASE + " WHERE c.course_code=?")) {

            ps.setString(1, courseCode);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapCourse(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to find course by code", e);
        }
    }

    private Optional<Course> findOne(String sql, long id) {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapCourse(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to find course", e);
        }
    }

    @Override
    public List<Course> findAll() {
        return findList(SELECT_BASE + " ORDER BY c.course_id", null);
    }

    @Override
    public List<Course> findByDepartment(long departmentId) {
        return findList(
                SELECT_BASE + " WHERE c.department_id=? ORDER BY c.course_id",
                departmentId
        );
    }

    private List<Course> findList(String sql, Long id) {

        List<Course> courses = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (id != null) {
                ps.setLong(1, id);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    courses.add(mapCourse(rs));
                }
            }

            return courses;

        } catch (SQLException e) {
            throw new DataAccessException("Failed to retrieve courses", e);
        }
    }

    private Course mapCourse(ResultSet rs) throws SQLException {

        Department department = new Department(
                rs.getLong("department_id"),
                rs.getString("department_code"),
                rs.getString("department_name"),
                rs.getString("department_description"),
                rs.getString("office_location")
        );

        return new Course(
                rs.getLong("course_id"),
                rs.getString("course_code"),
                rs.getString("course_name"),
                rs.getString("description"),
                rs.getInt("credit"),
                department,
                CourseStatus.valueOf(rs.getString("status"))
        );
    }

    @Override
    public boolean existsByCourseCode(String courseCode) {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT 1 FROM courses WHERE course_code=?")) {

            ps.setString(1, courseCode);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to check course code", e);
        }
    }

    @Override
    public boolean update(Course course) {

        if (course == null || course.getCourseId() == null) {
            throw new IllegalArgumentException(
                    "Course and course ID are required"
            );
        }

        String sql = """
            UPDATE courses
            SET course_code=?, course_name=?, description=?,
                credit=?, department_id=?, status=?
            WHERE course_id=?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getCourseName());
            ps.setString(3, course.getDescription());
            ps.setInt(4, course.getCredit());
            ps.setLong(5, course.getDepartment().getDepartmentId());
            ps.setString(6, course.getCourseStatus().name());
            ps.setLong(7, course.getCourseId());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                return true;
            }

            return findById(course.getCourseId()).isPresent();

        } catch (SQLException e) {
            throw new DataAccessException("Failed to update course", e);
        }
    }
}