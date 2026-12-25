package com.college.sms.dao;

import com.college.sms.model.Student;

import java.util.List ;
import java.util.Optional ;

public interface StudentDAO {

    Student save(Student student) ;

    Optional<Student> findById( long studentId ) ;
    Optional<Student> findByRegistrationNumber( String registerNumber ) ;

    List<Student> findAll() ;
    List<Student> findByDepartment( long departmentId ) ;

    boolean existsByEmail( String email ) ;
    boolean update( Student student ) ;
}
