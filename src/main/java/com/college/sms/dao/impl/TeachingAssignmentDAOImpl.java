package com.college.sms.dao.impl;

import com.college.sms.dao.TeachingAssignmentDAO;
import com.college.sms.exception.DataAccessException;
import com.college.sms.model.*;
import com.college.sms.util.DBConnection;

import java.sql.*;
import java.util.*;

public class TeachingAssignmentDAOImpl
        implements TeachingAssignmentDAO {

    private static final String SELECT_BASE = """
        SELECT assignment_id, teacher_id, course_id,
               semester_id, section, assigned_date
        FROM teaching_assignments
        """;

    @Override
    public TeachingAssignment save(TeachingAssignment assignment) {

        String sql = """
            INSERT INTO teaching_assignments
            (teacher_id, course_id, semester_id, section, assigned_date)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, assignment.getTeacher().getTeacherId());
            ps.setLong(2, assignment.getCourse().getCourseId());
            ps.setLong(3, assignment.getSemester().getSemesterId());
            ps.setString(4, assignment.getSection());
            ps.setDate(5, java.sql.Date.valueOf(assignment.getAssignedDate()));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "Assignment ID not generated"
                    );
                }

                return new TeachingAssignment(
                        rs.getLong(1),
                        assignment.getTeacher(),
                        assignment.getCourse(),
                        assignment.getSemester(),
                        assignment.getSection(),
                        assignment.getAssignedDate()
                );
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to save teaching assignment", e);
        }
    }

    @Override
    public Optional<TeachingAssignment> findById(long assignmentId) {
        return findOne(
                SELECT_BASE + " WHERE assignment_id=?",
                assignmentId
        );
    }

    @Override
    public List<TeachingAssignment> findByTeacher(long teacherId) {
        return findList(
                SELECT_BASE + " WHERE teacher_id=? ORDER BY assignment_id",
                teacherId
        );
    }

    @Override
    public List<TeachingAssignment> findByCourse(long courseId) {
        return findList(
                SELECT_BASE + " WHERE course_id=? ORDER BY assignment_id",
                courseId
        );
    }

    @Override
    public List<TeachingAssignment> findBySemester(long semesterId) {
        return findList(
                SELECT_BASE + " WHERE semester_id=? ORDER BY assignment_id",
                semesterId
        );
    }

    @Override
    public List<TeachingAssignment> findByTeacherAndSemester(
            long teacherId, long semesterId) {

        String sql = SELECT_BASE
                + " WHERE teacher_id=? AND semester_id=? ORDER BY assignment_id";

        List<TeachingAssignment> assignments = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, teacherId);
            ps.setLong(2, semesterId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    assignments.add(mapAssignment(rs));
                }
            }

            return assignments;

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to retrieve teacher assignments", e);
        }
    }

    private Optional<TeachingAssignment> findOne(
            String sql, long id) {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapAssignment(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to find teaching assignment", e);
        }
    }

    private List<TeachingAssignment> findList(
            String sql, long id) {

        List<TeachingAssignment> assignments = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    assignments.add(mapAssignment(rs));
                }
            }

            return assignments;

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to retrieve teaching assignments", e);
        }
    }

    private TeachingAssignment mapAssignment(ResultSet rs)
            throws SQLException {

        long teacherId = rs.getLong("teacher_id");
        long courseId = rs.getLong("course_id");
        long semesterId = rs.getLong("semester_id");

        Teacher teacher = new TeacherDAOImpl()
                .findById(teacherId)
                .orElseThrow(() -> new SQLException("Teacher not found"));

        Course course = new CourseDAOImpl()
                .findById(courseId)
                .orElseThrow(() -> new SQLException("Course not found"));

        Semester semester = new SemesterDAOImpl()
                .findById(semesterId)
                .orElseThrow(() -> new SQLException("Semester not found"));

        return new TeachingAssignment(
                rs.getLong("assignment_id"),
                teacher,
                course,
                semester,
                rs.getString("section"),
                rs.getDate("assigned_date").toLocalDate()
        );
    }

    @Override
    public boolean existsByTeacherCourseSemesterAndSection(
            long teacherId,
            long courseId,
            long semesterId,
            String section) {

        String sql = """
            SELECT 1
            FROM teaching_assignments
            WHERE teacher_id=?
              AND course_id=?
              AND semester_id=?
              AND section=?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, teacherId);
            ps.setLong(2, courseId);
            ps.setLong(3, semesterId);
            ps.setString(4, section);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to check teaching assignment", e);
        }
    }
}