package com.college.sms.dao.impl;

import com.college.sms.dao.DepartmentDAO;
import com.college.sms.exception.DataAccessException;
import com.college.sms.model.Department;
import com.college.sms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DepartmentDAOImpl implements DepartmentDAO {

    private static final String INSERT_SQL =
            """
            INSERT INTO departments
            (department_code, department_name, description, office_location)
            VALUES (?, ?, ?, ?)
            """;

    private static final String FIND_BY_ID_SQL =
            "SELECT * FROM departments WHERE department_id = ?";

    private static final String FIND_BY_CODE_SQL =
            "SELECT * FROM departments WHERE department_code = ?";

    private static final String FIND_ALL_SQL =
            "SELECT * FROM departments ORDER BY department_id";

    private static final String EXISTS_BY_CODE_SQL =
            "SELECT 1 FROM departments WHERE department_code = ?";

    private static final String UPDATE_SQL =
            """
            UPDATE departments
            SET department_code = ?,
                department_name = ?,
                description = ?,
                office_location = ?
            WHERE department_id = ?
            """;

    @Override
    public Department save(Department department) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, department.getDepartmentCode());
            statement.setString(2, department.getDepartmentName());
            statement.setString(3, department.getDescription());
            statement.setString(4, department.getOfficeLocation());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DataAccessException(
                        "Creating department failed"
                );
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {

                    long departmentId = generatedKeys.getLong(1);

                    return new Department(
                            departmentId,
                            department.getDepartmentCode(),
                            department.getDepartmentName(),
                            department.getDescription(),
                            department.getOfficeLocation()
                    );
                }
            }

            throw new DataAccessException(
                    "Creating department failed: no generated ID returned"
            );

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to save department",
                    e
            );
        }
    }

    @Override
    public Optional<Department> findById(long departmentId) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID_SQL)) {

            statement.setLong(1, departmentId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to find department by ID",
                    e
            );
        }
    }

    @Override
    public Optional<Department> findByDepartmentCode(
            String departmentCode) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_CODE_SQL)) {

            statement.setString(1, departmentCode);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to find department by code",
                    e
            );
        }
    }

    @Override
    public List<Department> findAll() {

        List<Department> departments = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                departments.add(mapRow(resultSet));
            }

            return departments;

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to retrieve departments",
                    e
            );
        }
    }

    @Override
    public boolean existsByDepartmentCode(String departmentCode) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(EXISTS_BY_CODE_SQL)) {

            statement.setString(1, departmentCode);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to check department code existence",
                    e
            );
        }
    }

    @Override
    public boolean update(Department department) {

        if (department.getDepartmentId() == null) {
            throw new IllegalArgumentException(
                    "Department ID is required for update"
            );
        }

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE_SQL)) {

            statement.setString(1, department.getDepartmentCode());
            statement.setString(2, department.getDepartmentName());
            statement.setString(3, department.getDescription());
            statement.setString(4, department.getOfficeLocation());
            statement.setLong(5, department.getDepartmentId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to update department",
                    e
            );
        }
    }

    private Department mapRow(ResultSet resultSet)
            throws SQLException {

        return new Department(
                resultSet.getLong("department_id"),
                resultSet.getString("department_code"),
                resultSet.getString("department_name"),
                resultSet.getString("description"),
                resultSet.getString("office_location")
        );
    }
}
