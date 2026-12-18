package com.collage.sms.model;

import com.collage.sms.enums.CourseStatus ;

public class Course {

    private final Long courseId ;
    private String courseCode ;
    private String courseName ;
    private String description ;
    private int credit ;
    private Department department ;
    private CourseStatus courseStatus ;

    public Course(String courseCode,
                  String courseName,
                  String description,
                  int credit,
                  Department department,
                  CourseStatus courseStatus) {

        this( null , courseCode , courseName ,description ,
        credit , department ,courseStatus ) ;
    }

    public Course(Long courseId,
                  String courseCode,
                  String courseName,
                  String description,
                  int credit,
                  Department department,
                  CourseStatus courseStatus) {

        this.courseId = courseId;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.description = description;
        this.credit = credit;
        this.department = department;
        this.courseStatus = courseStatus;
    }

    public Long getCourseId() {
        return courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getDescription() {
        return description;
    }

    public int getCredit() {
        return credit;
    }

    public Department getDepartment() {
        return department;
    }

    public CourseStatus getCourseStatus() {
        return courseStatus;
    }

    // Update methods
    public void updateCourseName(String courseName) {
        this.courseName = courseName;
    }

    public void updateDescription(String description) {
        this.description = description;
    }

    public void updateCredit( int credit ) {

        if( credit <= 0 ) {
            throw new IllegalArgumentException(
                    "Credit should be Greater than zero"
            ) ;
        }

        this.credit = credit ;
    }

    public void changeDepartment( Department department ) {
        this.department = department ;
    }

    public void activate() {
        this.courseStatus = CourseStatus.ACTIVE ;
    }

    public void inactive() {
        this.courseStatus = CourseStatus.INACTIVE ;
    }

    @Override
    public String toString() {
        return "Course{" +
                "courseId=" + courseId +
                ", courseCode='" + courseCode + '\'' +
                ", courseName='" + courseName + '\'' +
                ", credits=" + credit +
                ", department=" +
                (department != null ? department.getDepartmentName() : null) +
                ", status=" + courseStatus +
                '}';
    }
}
