package com.college.sms.model;

import com.college.sms.enums.StudentStatus;
import java.time.LocalDate ;

public class Student {

    private final Long studentId ;
    private String registerNumber ;

    private String firstName ;
    private String lastname ;

    private String phone;
    private String email ;

    private LocalDate dateOfBirth ;
    private LocalDate admissionDate ;

    private Department department ;
    private Address address ;
    private StudentStatus studentStatus ;

    public Student(String registerNumber,
                   String firstName,
                   String lastname,
                   String mobileNumber,
                   String email,
                   LocalDate dateOfBirth,
                   LocalDate admissionDate,
                   Department department,
                   Address address,
                   StudentStatus studentStatus) {

        this( null , registerNumber , firstName ,
              lastname , mobileNumber , email , dateOfBirth ,
                admissionDate , department , address , studentStatus  ) ;
    }

    public Student(Long studentId,
                   String registerNumber,
                   String firstName,
                   String lastname,
                   String mobileNumber,
                   String email,
                   LocalDate dateOfBirth,
                   LocalDate admissionDate,
                   Department department,
                   Address address,
                   StudentStatus studentStatus) {

        this.studentId = studentId;
        this.registerNumber = registerNumber;
        this.firstName = firstName;
        this.lastname = lastname ;
        this.email = email;
        this.phone = mobileNumber;
        this.dateOfBirth = dateOfBirth;
        this.admissionDate = admissionDate;
        this.department = department;
        this.address = address;
        this.studentStatus = studentStatus;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getRegistrationNumber() {
        return registerNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastname;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public LocalDate getAdmissionDate() {
        return admissionDate;
    }

    public Department getDepartment() {
        return department;
    }

    public Address getAddress() {
        return address;
    }

    public StudentStatus getStudentStatus() {
        return studentStatus;
    }

    public String getFullName() {
        return getFirstName() + " " + getLastName() ;
    }

    public void updateEmail( String email ) {
        this.email = email ;
    }

    public void updateMobileNumber( String mobileNumber ) {
        this.phone = mobileNumber ;
    }

    public void changeDepartment( Department department ) {
        this.department = department ;
    }

    public void updateAddress( Address address ) {
        this.address = address ;
    }

    public void activate() {
        this.studentStatus = StudentStatus.ACTIVE ;
    }

    public void deactivate() {
        this.studentStatus = StudentStatus.INACTIVE ;
    }

    @Override
    public String toString() {
        return "Student{" +
                " studentId=" + studentId +
                ", registerNumber='" + registerNumber + '\'' +
                 " Full Name= " + getFullName() +
                ", mobileNumber='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", studentStatus=" + studentStatus +
                '}';
    }


}
