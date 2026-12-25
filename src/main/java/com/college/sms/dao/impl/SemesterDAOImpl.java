package com.college.sms.dao.impl;

import com.college.sms.dao.SemesterDAO;
import com.college.sms.enums.SemesterStatus;
import com.college.sms.exception.DataAccessException;
import com.college.sms.model.Semester;
import com.college.sms.util.DBConnection;

import java.sql.*;
import java.util.*;

public class SemesterDAOImpl implements SemesterDAO {

    private static final String SELECT_ALL =
            "SELECT * FROM semesters";

    @Override
    public Semester save(Semester semester) {

        String sql = """
            INSERT INTO semesters
            (semester_number, academic_year, starting_date,
             ending_date, status)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, semester.getSemesterNumber());
            ps.setString(2, semester.getAcademicYear());
            ps.setDate(3, java.sql.Date.valueOf(semester.getStartingDate()));
            ps.setDate(4, java.sql.Date.valueOf(semester.getEndingDate()));
            ps.setString(5, semester.getSemesterStatus().name());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new SQLException("Semester ID not generated");
                }

                return new Semester(
                        rs.getLong(1),
                        semester.getSemesterNumber(),
                        semester.getAcademicYear(),
                        semester.getStartingDate(),
                        semester.getEndingDate(),
                        semester.getSemesterStatus()
                );
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to save semester", e);
        }
    }

    @Override
    public Optional<Semester> findById(long semesterId) {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     SELECT_ALL + " WHERE semester_id=?")) {

            ps.setLong(1, semesterId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapSemester(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to find semester", e);
        }
    }

    @Override
    public List<Semester> findAll() {
        return findList(SELECT_ALL + " ORDER BY semester_id", null);
    }

    @Override
    public List<Semester> findByAcademicYear(String academicYear) {
        return findList(
                SELECT_ALL + " WHERE academic_year=? ORDER BY semester_number",
                academicYear
        );
    }

    @Override
    public Optional<Semester> findActiveSemester() {

        List<Semester> semesters = findList(
                SELECT_ALL + " WHERE status=?",
                SemesterStatus.ACTIVE.name()
        );

        if (semesters.size() > 1) {
            throw new DataAccessException(
                    "More than one active semester exists"
            );
        }

        return semesters.stream().findFirst();
    }

    private List<Semester> findList(String sql, String value) {

        List<Semester> semesters = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (value != null) {
                ps.setString(1, value);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    semesters.add(mapSemester(rs));
                }
            }

            return semesters;

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to retrieve semesters", e);
        }
    }

    private Semester mapSemester(ResultSet rs) throws SQLException {

        return new Semester(
                rs.getLong("semester_id"),
                rs.getInt("semester_number"),
                rs.getString("academic_year"),
                rs.getDate("starting_date").toLocalDate(),
                rs.getDate("ending_date").toLocalDate(),
                SemesterStatus.valueOf(rs.getString("status"))
        );
    }

    @Override
    public boolean update(Semester semester) {

        if (semester == null || semester.getSemesterId() == null) {
            throw new IllegalArgumentException(
                    "Semester and semester ID are required"
            );
        }

        String sql = """
            UPDATE semesters
            SET semester_number=?, academic_year=?,
                starting_date=?, ending_date=?, status=?
            WHERE semester_id=?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, semester.getSemesterNumber());
            ps.setString(2, semester.getAcademicYear());
            ps.setDate(3, java.sql.Date.valueOf(semester.getStartingDate()));
            ps.setDate(4, java.sql.Date.valueOf(semester.getEndingDate()));
            ps.setString(5, semester.getSemesterStatus().name());
            ps.setLong(6, semester.getSemesterId());

            int rows = ps.executeUpdate();

            return rows > 0 || findById(semester.getSemesterId()).isPresent();

        } catch (SQLException e) {
            throw new DataAccessException("Failed to update semester", e);
        }
    }
}