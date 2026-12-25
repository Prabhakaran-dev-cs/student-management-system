package com.college.sms.service;

import com.college.sms.dao.DepartmentDAO;
import com.college.sms.dao.TeacherDAO;
import com.college.sms.model.Address;
import com.college.sms.model.Department;
import com.college.sms.model.Teacher;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TeacherService {

    private final TeacherDAO teacherDAO;
    private final DepartmentDAO departmentDAO;

    public TeacherService(
            TeacherDAO teacherDAO,
            DepartmentDAO departmentDAO) {

        this.teacherDAO = Objects.requireNonNull(teacherDAO);
        this.departmentDAO = Objects.requireNonNull(departmentDAO);
    }

    public Teacher registerTeacher(Teacher teacher) {

        validateTeacher(teacher);

        String employeeCode = teacher.getEmployeeCode().trim();
        String email = teacher.getEmail().trim();

        if (teacherDAO.findByEmployeeCode(employeeCode).isPresent()) {
            throw new IllegalStateException(
                    "Employee code already exists"
            );
        }

        if (teacherDAO.existsByEmail(email)) {
            throw new IllegalStateException(
                    "Teacher email already exists"
            );
        }

        Department department = getValidDepartment(teacher);

        Teacher normalized = createTeacher(
                null, teacher, employeeCode, email, department
        );

        return teacherDAO.save(normalized);
    }

    public Optional<Teacher> getTeacherById(long teacherId) {

        validateId(teacherId);

        return teacherDAO.findById(teacherId);
    }

    public Optional<Teacher> getTeacherByEmployeeCode(
            String employeeCode) {

        validateRequired(employeeCode, "Employee code");

        return teacherDAO.findByEmployeeCode(employeeCode.trim());
    }

    public List<Teacher> getAllTeachers() {
        return teacherDAO.findAll();
    }

    public List<Teacher> getTeachersByDepartment(long departmentId) {

        validateId(departmentId);

        departmentDAO.findById(departmentId)
                .orElseThrow(() -> new IllegalStateException(
                        "Department does not exist"
                ));

        return teacherDAO.findByDepartment(departmentId);
    }

    public boolean updateTeacher(Teacher teacher) {

        validateTeacher(teacher);

        if (teacher.getTeacherId() == null ||
                teacher.getTeacherId() <= 0) {
            throw new IllegalArgumentException(
                    "Valid teacher ID is required"
            );
        }

        Teacher existing = teacherDAO.findById(teacher.getTeacherId())
                .orElseThrow(() -> new IllegalStateException(
                        "Teacher does not exist"
                ));

        String employeeCode = teacher.getEmployeeCode().trim();
        String email = teacher.getEmail().trim();

        Optional<Teacher> sameCode =
                teacherDAO.findByEmployeeCode(employeeCode);

        if (sameCode.isPresent() &&
                !sameCode.get().getTeacherId()
                        .equals(teacher.getTeacherId())) {
            throw new IllegalStateException(
                    "Employee code already belongs to another teacher"
            );
        }

        if (!existing.getEmail().equalsIgnoreCase(email) &&
                teacherDAO.existsByEmail(email)) {
            throw new IllegalStateException(
                    "Email already belongs to another teacher"
            );
        }

        Department department = getValidDepartment(teacher);

        return teacherDAO.update(
                createTeacher(
                        teacher.getTeacherId(),
                        teacher,
                        employeeCode,
                        email,
                        department
                )
        );
    }

    private void validateTeacher(Teacher teacher) {

        if (teacher == null) {
            throw new IllegalArgumentException(
                    "Teacher cannot be null"
            );
        }

        validateRequired(teacher.getEmployeeCode(), "Employee code");
        validateRequired(teacher.getFirstName(), "First name");
        validateRequired(teacher.getLastName(), "Last name");
        validateRequired(teacher.getPhone(), "Phone number");
        validateRequired(teacher.getEmail(), "Email");
        validateRequired(teacher.getQualification(), "Qualification");
        validateRequired(teacher.getSpecialization(), "Specialization");

        if (!teacher.getEmail().trim().matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Invalid email address");
        }

        if (teacher.getJoiningDate() == null ||
                teacher.getJoiningDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Invalid joining date"
            );
        }

        if (teacher.getDepartment() == null ||
                teacher.getAddress() == null ||
                teacher.getTeacherStatus() == null) {
            throw new IllegalArgumentException(
                    "Department, address and teacher status are required"
            );
        }
        validateContact(teacher.getPhone(), teacher.getAddress());
    }

    private void validateContact(String phone, Address address) {
        if (!phone.trim().matches("^\\+?[0-9][0-9 -]{6,18}$")) {
            throw new IllegalArgumentException("Invalid phone number");
        }
        validateRequired(address.getHouseNumber(), "House number");
        validateRequired(address.getStreet(), "Street");
        validateRequired(address.getCity(), "City");
        validateRequired(address.getState(), "State");
        validateRequired(address.getPostalCode(), "Postal code");
        validateRequired(address.getCountry(), "Country");
    }

    private Department getValidDepartment(Teacher teacher) {

        Long departmentId = teacher.getDepartment().getDepartmentId();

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

    private Teacher createTeacher(
            Long teacherId,
            Teacher teacher,
            String employeeCode,
            String email,
            Department department) {

        return new Teacher(
                teacherId,
                employeeCode,
                teacher.getFirstName().trim(),
                teacher.getLastName().trim(),
                teacher.getPhone().trim(),
                email,
                teacher.getQualification().trim(),
                teacher.getSpecialization().trim(),
                teacher.getJoiningDate(),
                department,
                teacher.getAddress(),
                teacher.getTeacherStatus()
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
            throw new IllegalArgumentException("Invalid ID");
        }
    }
}