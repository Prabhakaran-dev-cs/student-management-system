package com.college.sms.dao.impl;

import com.college.sms.dao.EnrollmentDAO;
import com.college.sms.enums.EnrollmentStatus;
import com.college.sms.exception.DataAccessException;
import com.college.sms.model.*;
import com.college.sms.util.DBConnection;

import java.sql.*;
import java.util.*;

public class EnrollmentDAOImpl implements EnrollmentDAO {

    private static final String SELECT_BASE = """
        SELECT enrollment_id, student_id, course_id,
               semester_id, enrollment_date, section, status
        FROM enrollments
        """;

    @Override
    public Enrollment save(Enrollment enrollment) {

        String sql = """
            INSERT INTO enrollments
            (student_id, course_id, semester_id,
             enrollment_date, section, status)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, enrollment.getStudent().getStudentId());
            ps.setLong(2, enrollment.getCourse().getCourseId());
            ps.setLong(3, enrollment.getSemester().getSemesterId());
            ps.setDate(4, java.sql.Date.valueOf(enrollment.getEnrollmentDate()));
            ps.setString(5, enrollment.getSection());
            ps.setString(6, enrollment.getEnrollmentStatus().name());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "Enrollment ID not generated"
                    );
                }

                return new Enrollment(
                        rs.getLong(1),
                        enrollment.getStudent(),
                        enrollment.getCourse(),
                        enrollment.getSemester(),
                        enrollment.getEnrollmentDate(),
                        enrollment.getSection(),
                        enrollment.getEnrollmentStatus()
                );
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to save enrollment", e);
        }
    }

    @Override
    public Optional<Enrollment> findById(long enrollmentId) {
        return findOne(
                SELECT_BASE + " WHERE enrollment_id=?",
                enrollmentId
        );
    }

    @Override
    public List<Enrollment> findByStudent(long studentId) {
        return findList(
                SELECT_BASE + " WHERE student_id=? ORDER BY enrollment_id",
                studentId
        );
    }

    @Override
    public List<Enrollment> findByCourse(long courseId) {
        return findList(
                SELECT_BASE + " WHERE course_id=? ORDER BY enrollment_id",
                courseId
        );
    }

    @Override
    public List<Enrollment> findBySemester(long semesterId) {
        return findList(
                SELECT_BASE + " WHERE semester_id=? ORDER BY enrollment_id",
                semesterId
        );
    }

    @Override
    public List<Enrollment> findByStudentAndSemester(
            long studentId, long semesterId) {

        String sql = SELECT_BASE
                + " WHERE student_id=? AND semester_id=? ORDER BY enrollment_id";

        List<Enrollment> enrollments = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, studentId);
            ps.setLong(2, semesterId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapEnrollment(rs));
                }
            }

            return enrollments;

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to retrieve student enrollments", e);
        }
    }

    private Optional<Enrollment> findOne(String sql, long id) {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapEnrollment(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to find enrollment", e);
        }
    }

    private List<Enrollment> findList(String sql, long id) {

        List<Enrollment> enrollments = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapEnrollment(rs));
                }
            }

            return enrollments;

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to retrieve enrollments", e);
        }
    }

    private Enrollment mapEnrollment(ResultSet rs)
            throws SQLException {

        Student student = new StudentDAOImpl()
                .findById(rs.getLong("student_id"))
                .orElseThrow(() -> new SQLException("Student not found"));

        Course course = new CourseDAOImpl()
                .findById(rs.getLong("course_id"))
                .orElseThrow(() -> new SQLException("Course not found"));

        Semester semester = new SemesterDAOImpl()
                .findById(rs.getLong("semester_id"))
                .orElseThrow(() -> new SQLException("Semester not found"));

        return new Enrollment(
                rs.getLong("enrollment_id"),
                student,
                course,
                semester,
                rs.getDate("enrollment_date").toLocalDate(),
                rs.getString("section"),
                EnrollmentStatus.valueOf(rs.getString("status"))
        );
    }

    @Override
    public boolean existsByStudentCourseSemester(
            long studentId,
            long courseId,
            long semesterId) {

        String sql = """
            SELECT 1
            FROM enrollments
            WHERE student_id=?
              AND course_id=?
              AND semester_id=?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, studentId);
            ps.setLong(2, courseId);
            ps.setLong(3, semesterId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to check enrollment existence", e);
        }
    }
}