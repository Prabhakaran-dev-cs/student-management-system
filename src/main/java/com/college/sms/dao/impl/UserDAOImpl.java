package com.college.sms.dao.impl;

import com.college.sms.dao.UserDAO;
import com.college.sms.enums.UserRole;
import com.college.sms.enums.UserStatus;
import com.college.sms.exception.DataAccessException;
import com.college.sms.model.Student;
import com.college.sms.model.Teacher;
import com.college.sms.model.User;
import com.college.sms.util.DBConnection;

import java.sql.*;
import java.util.*;

public class UserDAOImpl implements UserDAO {

    private static final String INSERT_SQL = """
        INSERT INTO users
        (user_name, password_hash, email, role, status,
         create_at, last_login, student_id, teacher_id)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String SELECT_BASE =
            "SELECT * FROM users";

    @Override
    public User save(User user) {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUserName());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getRole().name());
            ps.setString(5, user.getUserStatus().name());
            ps.setTimestamp(6, Timestamp.valueOf(user.getCreateAt()));

            if (user.getLastLogin() == null) {
                ps.setNull(7, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(7, Timestamp.valueOf(user.getLastLogin()));
            }

            if (user.getStudent() == null) {
                ps.setNull(8, Types.BIGINT);
            } else {
                ps.setLong(8, user.getStudent().getStudentId());
            }

            if (user.getTeacher() == null) {
                ps.setNull(9, Types.BIGINT);
            } else {
                ps.setLong(9, user.getTeacher().getTeacherId());
            }

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new SQLException("User ID not generated");
                }

                return new User(
                        rs.getLong(1),
                        user.getUserName(),
                        user.getPasswordHash(),
                        user.getEmail(),
                        user.getRole(),
                        user.getUserStatus(),
                        user.getCreateAt(),
                        user.getLastLogin(),
                        user.getStudent(),
                        user.getTeacher()
                );
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to save user", e);
        }
    }

    @Override
    public Optional<User> findById(long userId) {
        return findOne(SELECT_BASE + " WHERE user_id=?", userId);
    }

    @Override
    public Optional<User> findByName(String userName) {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     SELECT_BASE + " WHERE user_name=?")) {

            ps.setString(1, userName);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapUser(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to find user by name", e);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     SELECT_BASE + " WHERE email=?")) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapUser(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to find user by email", e);
        }
    }

    @Override
    public List<User> findAll() {

        List<User> users = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     SELECT_BASE + " ORDER BY user_id");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapUser(rs));
            }

            return users;

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to retrieve users", e);
        }
    }

    private Optional<User> findOne(String sql, long id) {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapUser(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to find user", e);
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {

        UserRole role = UserRole.valueOf(rs.getString("role"));

        Student student = null;
        Teacher teacher = null;

        long studentId = rs.getLong("student_id");

        if (!rs.wasNull()) {
            student = new StudentDAOImpl()
                    .findById(studentId)
                    .orElseThrow(
                            () -> new SQLException("User student not found")
                    );
        }

        long teacherId = rs.getLong("teacher_id");

        if (!rs.wasNull()) {
            teacher = new TeacherDAOImpl()
                    .findById(teacherId)
                    .orElseThrow(
                            () -> new SQLException("User teacher not found")
                    );
        }

        Timestamp createTimestamp = rs.getTimestamp("create_at");
        Timestamp loginTimestamp = rs.getTimestamp("last_login");

        return new User(
                rs.getLong("user_id"),
                rs.getString("user_name"),
                rs.getString("password_hash"),
                rs.getString("email"),
                role,
                UserStatus.valueOf(rs.getString("status")),
                createTimestamp.toLocalDateTime(),
                loginTimestamp == null
                        ? null
                        : loginTimestamp.toLocalDateTime(),
                student,
                teacher
        );
    }

    @Override
    public boolean existsByUserName(String userName) {

        return exists(
                "SELECT 1 FROM users WHERE user_name=?",
                userName
        );
    }

    @Override
    public boolean existsByEmail(String email) {

        return exists(
                "SELECT 1 FROM users WHERE email=?",
                email
        );
    }

    private boolean exists(String sql, String value) {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, value);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to check user existence", e);
        }
    }

    @Override
    public boolean update(User user) {

        if (user == null || user.getUserId() == null) {
            throw new IllegalArgumentException(
                    "User and user ID are required"
            );
        }

        String sql = """
            UPDATE users
            SET user_name=?, password_hash=?, email=?, status=?
            WHERE user_id=?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getUserName());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getUserStatus().name());
            ps.setLong(5, user.getUserId());

            int rows = ps.executeUpdate();

            return rows > 0 || findById(user.getUserId()).isPresent();

        } catch (SQLException e) {
            throw new DataAccessException("Failed to update user", e);
        }
    }

    @Override
    public boolean updateLastLogin(long userId) {

        String sql = """
            UPDATE users
            SET last_login=?
            WHERE user_id=?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(
                    java.time.LocalDateTime.now()
            ));

            ps.setLong(2, userId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                return true;
            }

            return findById(userId).isPresent();

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to update last login", e);
        }
    }
}