
package com.college.sms.service;

import com.college.sms.dao.DepartmentDAO;
import com.college.sms.model.Department;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class DepartmentService {

    private final DepartmentDAO departmentDAO;

    public DepartmentService(DepartmentDAO departmentDAO) {
        this.departmentDAO = Objects.requireNonNull(
                departmentDAO,
                "DepartmentDAO cannot be null"
        );
    }

    // Create department
    public Department createDepartment(Department department) {

        validateDepartment(department);

        String departmentCode = department.getDepartmentCode().trim();

        if (departmentDAO.existsByDepartmentCode(departmentCode)) {
            throw new IllegalStateException(
                    "Department code already exists"
            );
        }

        Department normalizedDepartment = normalize(department);

        return departmentDAO.save(normalizedDepartment);
    }

    // Find department by ID
    public Optional<Department> getDepartmentById(long departmentId) {

        if (departmentId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid department ID"
            );
        }

        return departmentDAO.findById(departmentId);
    }

    // Find department by code
    public Optional<Department> getDepartmentByCode(String departmentCode) {

        validateRequired(departmentCode, "Department code");

        return departmentDAO.findByDepartmentCode(
                departmentCode.trim()
        );
    }

    // Retrieve all departments
    public List<Department> getAllDepartments() {

        return departmentDAO.findAll();
    }

    // Update department
    public boolean updateDepartment(Department department) {

        validateDepartment(department);

        if (department.getDepartmentId() == null ||
                department.getDepartmentId() <= 0) {

            throw new IllegalArgumentException(
                    "Valid department ID is required"
            );
        }

        Optional<Department> existingDepartment =
                departmentDAO.findById(department.getDepartmentId());

        if (existingDepartment.isEmpty()) {
            throw new IllegalStateException(
                    "Department does not exist"
            );
        }

        String departmentCode = department.getDepartmentCode().trim();

        Optional<Department> departmentWithSameCode =
                departmentDAO.findByDepartmentCode(departmentCode);

        if (departmentWithSameCode.isPresent() &&
                !departmentWithSameCode.get()
                        .getDepartmentId()
                        .equals(department.getDepartmentId())) {

            throw new IllegalStateException(
                    "Department code already belongs to another department"
            );
        }

        return departmentDAO.update(normalize(department));
    }

    // Validate department details
    private void validateDepartment(Department department) {

        if (department == null) {
            throw new IllegalArgumentException(
                    "Department cannot be null"
            );
        }

        validateRequired(
                department.getDepartmentCode(),
                "Department code"
        );

        validateRequired(
                department.getDepartmentName(),
                "Department name"
        );
    }

    // Validate required strings
    private void validateRequired(String value, String fieldName) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty"
            );
        }
    }

    // Create a normalized Department object
    private Department normalize(Department department) {

        return new Department(
                department.getDepartmentId(),
                department.getDepartmentCode().trim(),
                department.getDepartmentName().trim(),
                department.getDescription() == null
                        ? null : department.getDescription().trim(),
                department.getOfficeLocation() == null
                        ? null : department.getOfficeLocation().trim()
        );
    }
}
