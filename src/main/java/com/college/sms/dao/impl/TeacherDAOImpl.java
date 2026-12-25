package com.college.sms.dao.impl;

import com.college.sms.dao.TeacherDAO;
import com.college.sms.enums.TeacherStatus;
import com.college.sms.exception.DataAccessException;
import com.college.sms.model.*;
import com.college.sms.util.DBConnection;

import java.sql.*;
import java.util.*;

public class TeacherDAOImpl implements TeacherDAO {

    private static final String INSERT_ADDRESS = """
        INSERT INTO addresses
        (house_number, street, city, state, postal_code, country)
        VALUES (?, ?, ?, ?, ?, ?)
        """;

    private static final String INSERT_TEACHER = """
        INSERT INTO teachers
        (employee_code, first_name, last_name, phone, email,
         qualification, specialization, joining_date,
         department_id, address_id, status)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String SELECT_BASE = """
        SELECT t.*, d.department_code, d.department_name,
               d.description AS department_description,
               d.office_location,
               a.house_number, a.street, a.city, a.state,
               a.postal_code, a.country
        FROM teachers t
        JOIN departments d ON t.department_id = d.department_id
        JOIN addresses a ON t.address_id = a.address_id
        """;

    private static final String UPDATE_TEACHER = """
        UPDATE teachers
        SET employee_code=?, first_name=?, last_name=?,
            phone=?, email=?, qualification=?, specialization=?,
            joining_date=?, department_id=?, status=?
        WHERE teacher_id=?
        """;

    @Override
    public Teacher save(Teacher teacher) {

        String sql = INSERT_TEACHER;

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                long addressId;

                try (PreparedStatement ps = con.prepareStatement(
                        INSERT_ADDRESS, Statement.RETURN_GENERATED_KEYS)) {

                    Address a = teacher.getAddress();

                    ps.setString(1, a.getHouseNo());
                    ps.setString(2, a.getStreet());
                    ps.setString(3, a.getCity());
                    ps.setString(4, a.getState());
                    ps.setString(5, a.getPostalCode());
                    ps.setString(6, a.getCountry());
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Address ID not generated");
                        }
                        addressId = rs.getLong(1);
                    }
                }

                long teacherId;

                try (PreparedStatement ps = con.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, teacher.getEmployeeCode());
                    ps.setString(2, teacher.getFirstName());
                    ps.setString(3, teacher.getLastName());
                    ps.setString(4, teacher.getPhone());
                    ps.setString(5, teacher.getEmail());
                    ps.setString(6, teacher.getQualification());
                    ps.setString(7, teacher.getSpecialization());
                    ps.setDate(8, java.sql.Date.valueOf(teacher.getJoiningDate()));
                    ps.setLong(9, teacher.getDepartment().getDepartmentId());
                    ps.setLong(10, addressId);
                    ps.setString(11, teacher.getTeacherStatus().name());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Teacher ID not generated");
                        }
                        teacherId = rs.getLong(1);
                    }
                }

                con.commit();

                Address address = new Address(
                        addressId,
                        teacher.getAddress().getHouseNo(),
                        teacher.getAddress().getStreet(),
                        teacher.getAddress().getCity(),
                        teacher.getAddress().getState(),
                        teacher.getAddress().getPostalCode(),
                        teacher.getAddress().getCountry()
                );

                return new Teacher(
                        teacherId,
                        teacher.getEmployeeCode(),
                        teacher.getFirstName(),
                        teacher.getLastName(),
                        teacher.getPhone(),
                        teacher.getEmail(),
                        teacher.getQualification(),
                        teacher.getSpecialization(),
                        teacher.getJoiningDate(),
                        teacher.getDepartment(),
                        address,
                        teacher.getTeacherStatus()
                );

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to save teacher", e);
        }
    }

    @Override
    public Optional<Teacher> findById(long teacherId) {
        return findOne(SELECT_BASE + " WHERE t.teacher_id=?", teacherId);
    }

    @Override
    public Optional<Teacher> findByEmployeeCode(String employeeCode) {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     SELECT_BASE + " WHERE t.employee_code=?")) {

            ps.setString(1, employeeCode);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapTeacher(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to find teacher by employee code", e);
        }
    }

    private Optional<Teacher> findOne(String sql, long id) {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapTeacher(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to find teacher", e);
        }
    }

    @Override
    public List<Teacher> findAll() {
        return findList(SELECT_BASE + " ORDER BY t.teacher_id", null);
    }

    @Override
    public List<Teacher> findByDepartment(long departmentId) {
        return findList(
                SELECT_BASE + " WHERE t.department_id=? ORDER BY t.teacher_id",
                departmentId
        );
    }

    private List<Teacher> findList(String sql, Long id) {

        List<Teacher> teachers = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (id != null) {
                ps.setLong(1, id);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    teachers.add(mapTeacher(rs));
                }
            }

            return teachers;

        } catch (SQLException e) {
            throw new DataAccessException("Failed to retrieve teachers", e);
        }
    }

    private Teacher mapTeacher(ResultSet rs) throws SQLException {

        Department department = new Department(
                rs.getLong("department_id"),
                rs.getString("department_code"),
                rs.getString("department_name"),
                rs.getString("department_description"),
                rs.getString("office_location")
        );

        Address address = new Address(
                rs.getLong("address_id"),
                rs.getString("house_number"),
                rs.getString("street"),
                rs.getString("city"),
                rs.getString("state"),
                rs.getString("postal_code"),
                rs.getString("country")
        );

        return new Teacher(
                rs.getLong("teacher_id"),
                rs.getString("employee_code"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getString("qualification"),
                rs.getString("specialization"),
                rs.getDate("joining_date").toLocalDate(),
                department,
                address,
                TeacherStatus.valueOf(rs.getString("status"))
        );
    }

    @Override
    public boolean existsByEmail(String email) {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT 1 FROM teachers WHERE email=?")) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to check teacher email", e);
        }
    }

    @Override
    public boolean update(Teacher teacher) {

        if (teacher == null || teacher.getTeacherId() == null) {
            throw new IllegalArgumentException(
                    "Teacher and teacher ID are required"
            );
        }

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                Address a = teacher.getAddress();

                if (a == null) {
                    throw new IllegalArgumentException(
                            "Teacher address is required"
                    );
                }

                try (PreparedStatement ps = con.prepareStatement("""
                        UPDATE addresses
                        SET house_number=?, street=?, city=?, state=?,
                            postal_code=?, country=?
                        WHERE address_id=(SELECT address_id FROM teachers
                                          WHERE teacher_id=?)
                        """)) {

                    ps.setString(1, a.getHouseNo());
                    ps.setString(2, a.getStreet());
                    ps.setString(3, a.getCity());
                    ps.setString(4, a.getState());
                    ps.setString(5, a.getPostalCode());
                    ps.setString(6, a.getCountry());
                    ps.setLong(7, teacher.getTeacherId());
                    ps.executeUpdate();
                }

                int rows;

                try (PreparedStatement ps =
                             con.prepareStatement(UPDATE_TEACHER)) {

                    ps.setString(1, teacher.getEmployeeCode());
                    ps.setString(2, teacher.getFirstName());
                    ps.setString(3, teacher.getLastName());
                    ps.setString(4, teacher.getPhone());
                    ps.setString(5, teacher.getEmail());
                    ps.setString(6, teacher.getQualification());
                    ps.setString(7, teacher.getSpecialization());
                    ps.setDate(8, java.sql.Date.valueOf(teacher.getJoiningDate()));
                    ps.setLong(9, teacher.getDepartment().getDepartmentId());
                    ps.setString(10, teacher.getTeacherStatus().name());
                    ps.setLong(11, teacher.getTeacherId());

                    rows = ps.executeUpdate();
                }

                if (rows == 0) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "SELECT 1 FROM teachers WHERE teacher_id=?")) {
                        ps.setLong(1, teacher.getTeacherId());

                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Teacher not found");
                            }
                        }
                    }
                }

                con.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to update teacher", e);
        }
    }
}