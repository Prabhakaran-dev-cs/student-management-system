
package com.college.sms.dao.impl;

import com.college.sms.dao.StudentDAO;
import com.college.sms.enums.StudentStatus;
import com.college.sms.exception.DataAccessException;
import com.college.sms.model.*;
import com.college.sms.util.DBConnection;

import java.sql.*;
import java.util.*;

public class StudentDAOImpl implements StudentDAO {

    private static final String INSERT_ADDRESS = """
        INSERT INTO addresses
        (house_number, street, city, state, postal_code, country)
        VALUES (?, ?, ?, ?, ?, ?)
        """;

    private static final String INSERT_STUDENT = """
        INSERT INTO students
        (registration_number, first_name, last_name, email, phone,
         date_of_birth, admission_date, department_id, address_id, status)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String FIND_BY_ID = """
        SELECT * FROM students WHERE student_id = ?
        """;

    private static final String FIND_BY_REGISTRATION = """
        SELECT * FROM students WHERE registration_number = ?
        """;

    private static final String FIND_ALL = """
        SELECT * FROM students ORDER BY student_id
        """;

    private static final String FIND_BY_DEPARTMENT = """
        SELECT * FROM students WHERE department_id = ?
        ORDER BY student_id
        """;

    private static final String EXISTS_EMAIL = """
        SELECT 1 FROM students WHERE email = ?
        """;

    private static final String UPDATE_STUDENT = """
        UPDATE students SET registration_number = ?, first_name = ?,
        last_name = ?, email = ?, phone = ?, date_of_birth = ?,
        admission_date = ?, department_id = ?, status = ?
        WHERE student_id = ?
        """;

    @Override
    public Student save(Student student) {

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                long addressId;

                try (PreparedStatement ps =
                             con.prepareStatement(
                                     INSERT_ADDRESS,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    Address a = student.getAddress();

                    ps.setString(1, a.getHouseNumber());
                    ps.setString(2, a.getStreet());
                    ps.setString(3, a.getCity());
                    ps.setString(4, a.getState());
                    ps.setString(5, a.getPostalCode());
                    ps.setString(6, a.getCountry());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "Address ID was not generated");
                        }
                        addressId = rs.getLong(1);
                    }
                }

                long studentId;

                try (PreparedStatement ps =
                             con.prepareStatement(
                                     INSERT_STUDENT,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, student.getRegistrationNumber());
                    ps.setString(2, student.getFirstName());
                    ps.setString(3, student.getLastName());
                    ps.setString(4, student.getEmail());
                    ps.setString(5, student.getPhone());
                    ps.setDate(6, java.sql.Date.valueOf(student.getDateOfBirth()));
                    ps.setDate(7, java.sql.Date.valueOf(student.getAdmissionDate()));
                    ps.setLong(8, student.getDepartment().getDepartmentId());
                    ps.setLong(9, addressId);
                    ps.setString(10, student.getStudentStatus().name());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "Student ID was not generated");
                        }
                        studentId = rs.getLong(1);
                    }
                }

                con.commit();

                Address address = new Address(
                        addressId,
                        student.getAddress().getHouseNumber(),
                        student.getAddress().getStreet(),
                        student.getAddress().getCity(),
                        student.getAddress().getState(),
                        student.getAddress().getPostalCode(),
                        student.getAddress().getCountry()
                );

                return new Student(
                        studentId,
                        student.getRegistrationNumber(),
                        student.getFirstName(),
                        student.getLastName(),
                        student.getPhone(),
                        student.getEmail(),
                        student.getDateOfBirth(),
                        student.getAdmissionDate(),
                        student.getDepartment(),
                        address,
                        student.getStudentStatus()
                );

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to save student", e);
        }
    }

    @Override
    public Optional<Student> findById(long id) {
        return findOne(FIND_BY_ID, id);
    }

    @Override
    public Optional<Student> findByRegistrationNumber(String number) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(FIND_BY_REGISTRATION)) {

            ps.setString(1, number);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapStudent(con, rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to find student by registration number", e);
        }
    }

    private Optional<Student> findOne(String sql, long id) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapStudent(con, rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to find student", e);
        }
    }

    @Override
    public List<Student> findAll() {
        return findList(FIND_ALL, null);
    }

    @Override
    public List<Student> findByDepartment(long departmentId) {
        return findList(FIND_BY_DEPARTMENT, departmentId);
    }

    private List<Student> findList(String sql, Long id) {
        List<Student> students = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (id != null) {
                ps.setLong(1, id);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapStudent(con, rs));
                }
            }

            return students;

        } catch (SQLException e) {
            throw new DataAccessException("Failed to retrieve students", e);
        }
    }

    private Student mapStudent(Connection con, ResultSet rs)
            throws SQLException {

        Department department;

        try (PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM departments WHERE department_id = ?")) {

            ps.setLong(1, rs.getLong("department_id"));

            try (ResultSet dr = ps.executeQuery()) {
                if (!dr.next()) {
                    throw new SQLException("Student department not found");
                }

                department = new Department(
                        dr.getLong("department_id"),
                        dr.getString("department_code"),
                        dr.getString("department_name"),
                        dr.getString("description"),
                        dr.getString("office_location")
                );
            }
        }

        Address address;

        try (PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM addresses WHERE address_id = ?")) {

            ps.setLong(1, rs.getLong("address_id"));

            try (ResultSet ar = ps.executeQuery()) {
                if (!ar.next()) {
                    throw new SQLException("Student address not found");
                }

                address = new Address(
                        ar.getLong("address_id"),
                        ar.getString("house_number"),
                        ar.getString("street"),
                        ar.getString("city"),
                        ar.getString("state"),
                        ar.getString("postal_code"),
                        ar.getString("country")
                );
            }
        }

        return new Student(
                rs.getLong("student_id"),
                rs.getString("registration_number"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getDate("date_of_birth").toLocalDate(),
                rs.getDate("admission_date").toLocalDate(),
                department,
                address,
                StudentStatus.valueOf(rs.getString("status"))
        );
    }

    @Override
    public boolean existsByEmail(String email) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(EXISTS_EMAIL)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to check student email", e);
        }
    }

    @Override
    public boolean update(Student student) {

        if (student.getStudentId() == null) {
            throw new IllegalArgumentException("Student ID is required");
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                Address a = student.getAddress();

                try (PreparedStatement ps = con.prepareStatement("""
                        UPDATE addresses SET house_number=?, street=?,
                        city=?, state=?, postal_code=?, country=?
                        WHERE address_id=(SELECT address_id FROM students
                                          WHERE student_id=?)
                        """)) {

                    ps.setString(1, a.getHouseNumber());
                    ps.setString(2, a.getStreet());
                    ps.setString(3, a.getCity());
                    ps.setString(4, a.getState());
                    ps.setString(5, a.getPostalCode());
                    ps.setString(6, a.getCountry());
                    ps.setLong(7, student.getStudentId());
                    ps.executeUpdate();
                }

                int rows;

                try (PreparedStatement ps =
                             con.prepareStatement(UPDATE_STUDENT)) {

                    ps.setString(1, student.getRegistrationNumber());
                    ps.setString(2, student.getFirstName());
                    ps.setString(3, student.getLastName());
                    ps.setString(4, student.getEmail());
                    ps.setString(5, student.getPhone());
                    ps.setDate(6, java.sql.Date.valueOf(student.getDateOfBirth()));
                    ps.setDate(7, java.sql.Date.valueOf(student.getAdmissionDate()));
                    ps.setLong(8, student.getDepartment().getDepartmentId());
                    ps.setString(9, student.getStudentStatus().name());
                    ps.setLong(10, student.getStudentId());

                    rows = ps.executeUpdate();
                }

                if (rows == 0) {
                    throw new SQLException("Student not found");
                }

                con.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to update student", e);
        }
    }
}
