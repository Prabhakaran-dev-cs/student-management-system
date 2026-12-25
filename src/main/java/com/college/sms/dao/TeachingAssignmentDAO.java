package com.college.sms.dao;

import com.college.sms.model.TeachingAssignment;

import java.util.List ;
import java.util.Optional ;

public interface TeachingAssignmentDAO {

    TeachingAssignment save( TeachingAssignment teachingAssignment ) ;

    Optional<TeachingAssignment> findById( long assignmentId ) ;

    List<TeachingAssignment> findByTeacher( long teacherId ) ;
    List<TeachingAssignment> findByCourse( long courseId ) ;
    List<TeachingAssignment> findBySemester( long semesterId ) ;
    List<TeachingAssignment> findByTeacherAndSemester(
            long teacherId ,
            long semesterId
    ) ;

    boolean existsByTeacherCourseSemesterAndSection(
            long teacherId ,
            long courseId ,
            long semesterId ,
            String section
    ) ;
}
