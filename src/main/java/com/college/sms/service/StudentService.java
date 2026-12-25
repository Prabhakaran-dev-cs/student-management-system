
package com.college.sms.service;

import com.college.sms.dao.DepartmentDAO;
import com.college.sms.dao.StudentDAO;
import com.college.sms.model.Address;
import com.college.sms.model.Department;
import com.college.sms.model.Student;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class StudentService {

    private final StudentDAO studentDAO;
    private final DepartmentDAO departmentDAO;

    public StudentService(
            StudentDAO studentDAO,
            DepartmentDAO departmentDAO) {

        this.studentDAO = Objects.requireNonNull(
                studentDAO, "StudentDAO cannot be null"
        );

        this.departmentDAO = Objects.requireNonNull(
                departmentDAO, "DepartmentDAO cannot be null"
        );
    }

    // Register a new student
    public Student registerStudent(Student student) {

        validateStudent(student);

        String registerNumber =
                student.getRegistrationNumber().trim();

        String email = student.getEmail().trim();

        // Check duplicate registration number
        if (studentDAO.findByRegistrationNumber(registerNumber).isPresent()) {
            throw new IllegalStateException(
                    "Registration number already exists"
            );
        }

        // Check duplicate email
        if (studentDAO.existsByEmail(email)) {
            throw new IllegalStateException(
                    "Student email already exists"
            );
        }

        // Verify department
        Department department = getValidDepartment(student);

        Student normalizedStudent = createStudent(
                null,
                student,
                registerNumber,
                email,
                department
        );

        return studentDAO.save(normalizedStudent);
    }

    // Find student by ID
    public Optional<Student> getStudentById(long studentId) {

        if (studentId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid student ID"
            );
        }

        return studentDAO.findById(studentId);
    }

    // Find student by registration number
    public Optional<Student> getStudentByRegistrationNumber(
            String registerNumber) {

        validateRequired(registerNumber, "Registration number");

        return studentDAO.findByRegistrationNumber(
                registerNumber.trim()
        );
    }

    // Retrieve all students
    public List<Student> getAllStudents() {

        return studentDAO.findAll();
    }

    // Retrieve students by department
    public List<Student> getStudentsByDepartment(long departmentId) {

        if (departmentId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid department ID"
            );
        }

        if (departmentDAO.findById(departmentId).isEmpty()) {
            throw new IllegalStateException(
                    "Department does not exist"
            );
        }

        return studentDAO.findByDepartment(departmentId);
    }

    // Update student
    public boolean updateStudent(Student student) {

        validateStudent(student);

        if (student.getStudentId() == null ||
                student.getStudentId() <= 0) {

            throw new IllegalArgumentException(
                    "Valid student ID is required"
            );
        }

        Student existingStudent = studentDAO
                .findById(student.getStudentId())
                .orElseThrow(() -> new IllegalStateException(
                        "Student does not exist"
                ));

        String registerNumber =
                student.getRegistrationNumber().trim();

        String email = student.getEmail().trim();

        // Check whether registration number belongs to another student
        Optional<Student> studentWithSameRegistration =
                studentDAO.findByRegistrationNumber(registerNumber);

        if (studentWithSameRegistration.isPresent() &&
                !studentWithSameRegistration.get()
                        .getStudentId()
                        .equals(student.getStudentId())) {

            throw new IllegalStateException(
                    "Registration number already belongs to another student"
            );
        }

        // Check email only when it has changed
        if (!existingStudent.getEmail().equalsIgnoreCase(email) &&
                studentDAO.existsByEmail(email)) {

            throw new IllegalStateException(
                    "Email already belongs to another student"
            );
        }

        // Verify department
        Department department = getValidDepartment(student);

        Student normalizedStudent = createStudent(
                student.getStudentId(),
                student,
                registerNumber,
                email,
                department
        );

        return studentDAO.update(normalizedStudent);
    }

    // Validate student details
    private void validateStudent(Student student) {

        if (student == null) {
            throw new IllegalArgumentException(
                    "Student cannot be null"
            );
        }

        validateRequired(
                student.getRegistrationNumber(),
                "Registration number"
        );

        validateRequired(
                student.getFirstName(),
                "First name"
        );

        validateRequired(
                student.getLastName(),
                "Last name"
        );

        validateRequired(
                student.getPhone(),
                "Phone number"
        );

        validateRequired(
                student.getEmail(),
                "Email"
        );

        if (!student.getEmail().trim().matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            throw new IllegalArgumentException(
                    "Invalid email address"
            );
        }

        if (student.getDateOfBirth() == null ||
                student.getAdmissionDate() == null) {

            throw new IllegalArgumentException(
                    "Date of birth and admission date are required"
            );
        }

        if (student.getDateOfBirth().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Date of birth cannot be in the future"
            );
        }

        if (student.getDateOfBirth().isAfter(student.getAdmissionDate())) {
            throw new IllegalArgumentException(
                    "Date of birth cannot be after admission date"
            );
        }

        if (student.getDepartment() == null) {
            throw new IllegalArgumentException(
                    "Student department is required"
            );
        }

        if (student.getAddress() == null) {
            throw new IllegalArgumentException(
                    "Student address is required"
            );
        }

        if (student.getStudentStatus() == null) {
            throw new IllegalArgumentException(
                    "Student status is required"
            );
        }
        validateContact(student.getPhone(), student.getAddress());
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

    // Verify and retrieve department
    private Department getValidDepartment(Student student) {

        Long departmentId = student.getDepartment().getDepartmentId();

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

    // Create a normalized Student object
    private Student createStudent(
            Long studentId,
            Student student,
            String registerNumber,
            String email,
            Department department) {

        return new Student(
                studentId,
                registerNumber,
                student.getFirstName().trim(),
                student.getLastName().trim(),
                student.getPhone().trim(),
                email,
                student.getDateOfBirth(),
                student.getAdmissionDate(),
                department,
                student.getAddress(),
                student.getStudentStatus()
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
}
