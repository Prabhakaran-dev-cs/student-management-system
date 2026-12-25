package com.college.sms.dao;

import com.college.sms.model.Semester;

import java.util.List ;
import java.util.Optional ;

public interface SemesterDAO {

    Semester save( Semester semester ) ;

    Optional<Semester> findById( long semesterId ) ;

    List<Semester> findAll() ;
    List<Semester> findByAcademicYear( String academicYear ) ;

    Optional<Semester> findActiveSemester() ;

    boolean update( Semester semester ) ;
}
