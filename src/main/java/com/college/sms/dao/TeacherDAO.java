package com.college.sms.dao;

import com.college.sms.model.Teacher;

import java.util.List ;
import java.util.Optional ;

public interface TeacherDAO {

    Teacher save( Teacher teacher ) ;

    Optional<Teacher> findById( long teacherId ) ;
    Optional<Teacher> findByEmployeeCode( String employeeCode ) ;

    List<Teacher> findAll() ;
    List<Teacher> findByDepartment( long departmentId ) ;

    boolean existsByEmail( String email ) ;
    boolean update( Teacher teacher ) ;
}
