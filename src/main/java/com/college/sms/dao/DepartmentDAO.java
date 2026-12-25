package com.college.sms.dao;

import com.college.sms.model.Department;

import java.util.List ;
import java.util.Optional ;

public interface DepartmentDAO {

    Department save( Department department ) ;

    Optional<Department> findById( long departmentId ) ;
    Optional<Department> findByDepartmentCode( String departmentCode ) ;

    List<Department> findAll() ;

    boolean existsByDepartmentCode( String departmentCode ) ;
    boolean update( Department department ) ;
}
