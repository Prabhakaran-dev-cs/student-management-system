package com.college.sms.dao;

import com.college.sms.model.Course;

import java.util.List ;
import java.util.Optional ;

public interface CourseDAO {

    Course save( Course course ) ;

    Optional<Course> findById( long courseId ) ;
    Optional<Course> findByCourseCode( String courseCode ) ;

    List<Course> findAll() ;
    List<Course> findByDepartment( long departmentId ) ;

    boolean existsByCourseCode( String courseCode ) ;
    boolean update( Course course ) ;
}
