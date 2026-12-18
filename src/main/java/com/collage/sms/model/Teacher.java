package com.collage.sms.model;

import java.time.LocalDate ;
import com.collage.sms.enums.TeacherStatus ;

public class Teacher {

    private final Long teacherId ;
    private String employeeCode ;

    private String firstName ;
    private String lastName ;

    private String phone ;
    private String email ;

    private String qualification ;
    private String specialization ;

    private LocalDate joiningDate ;
    private Department department ;
    private Address address ;
    private TeacherStatus teacherStatus ;

    public Teacher(String employeeCode,
                   String firstName,
                   String lastName,
                   String phone,
                   String email,
                   String qualification,
                   String specialization,
                   LocalDate joiningDate,
                   Department department,
                   Address address,
                   TeacherStatus teacherStatus) {

        this( null , employeeCode , firstName , lastName ,
                phone , email ,qualification ,specialization ,
                joiningDate , department , address , teacherStatus ) ;
    }

    public Teacher(Long teacherId,
                   String employeeCode,
                   String firstName,
                   String lastName,
                   String phone,
                   String email,
                   String qualification,
                   String specialization,
                   LocalDate joiningDate,
                   Department department,
                   Address address,
                   TeacherStatus teacherStatus ) {

        this.teacherId = teacherId;
        this.employeeCode = employeeCode;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
        this.qualification = qualification;
        this.specialization = specialization;
        this.joiningDate = joiningDate;
        this.department = department;
        this.address = address;
        this.teacherStatus = teacherStatus;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getQualification() {
        return qualification;
    }

    public String getSpecialization() {
        return specialization;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public Department getDepartment() {
        return department;
    }

    public Address getAddress() {
        return address;
    }

    public TeacherStatus getTeacherStatus() {
        return teacherStatus;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public void updateEmail(String email) {
        this.email = email;
    }

    public void updatePhone(String phone) {
        this.phone = phone;
    }

    public void updateQualification(String qualification) {
        this.qualification = qualification;
    }

    public void updateSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public void changeDepartment(Department department) {
        this.department = department;
    }

    public void updateAddress(Address address) {
        this.address = address;
    }

    public void activate() {
        this.teacherStatus = TeacherStatus.ACTIVE;
    }

    public void deactivate() {
        this.teacherStatus = TeacherStatus.INACTIVE;
    }

    @Override
    public String toString() {
        return "Teacher{" +
                "teacherId=" + teacherId +
                ", employeeCode='" + employeeCode + '\'' +
                ", fullName='" + getFullName() + '\'' +
                ", email='" + email + '\'' +
                ", department=" +
                (department != null ? department.getDepartmentName() : null) +
                ", status=" + teacherStatus +
                '}';
    }
}
