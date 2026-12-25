package com.college.sms.dao;

import com.college.sms.model.Enrollment;

import java.util.List ;
import java.util.Optional ;

public interface EnrollmentDAO {

    Enrollment save( Enrollment enrollment ) ;

    Optional<Enrollment> findById( long enrollmentId ) ;

    List<Enrollment> findByStudent( long studentId ) ;
    List<Enrollment> findByCourse( long courseId ) ;
    List<Enrollment> findBySemester( long semesterId ) ;
    List<Enrollment> findByStudentAndSemester(
            long studentId ,
            long semesterId
    ) ;

    boolean existsByStudentCourseSemester(
            long studentId ,
            long courseId ,
            long semesterId
    ) ;

}
