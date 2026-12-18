
package com.collage.sms.model ;

import java.time.LocalDate;

public class TeachingAssignment {

    private final Long assignmentId;
    private Teacher teacher;
    private Course course;
    private Semester semester;
    private String section;
    private LocalDate assignedDate;

    // Constructor for a new assignment
    public TeachingAssignment(
            Teacher teacher,
            Course course,
            Semester semester,
            String section,
            LocalDate assignedDate
    ) {
        this(null, teacher, course, semester, section, assignedDate);
    }

    // Constructor for an assignment retrieved from database
    public TeachingAssignment(
            Long assignmentId,
            Teacher teacher,
            Course course,
            Semester semester,
            String section,
            LocalDate assignedDate
    ) {
        this.assignmentId = assignmentId;
        this.teacher = teacher;
        this.course = course;
        this.semester = semester;
        this.section = section;
        this.assignedDate = assignedDate;
    }

    // Getters
    public Long getAssignmentId() {
        return assignmentId;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public Course getCourse() {
        return course;
    }

    public Semester getSemester() {
        return semester;
    }

    public String getSection() {
        return section;
    }

    public LocalDate getAssignedDate() {
        return assignedDate;
    }

    // Update methods
    public void changeTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    public void changeSection(String section) {
        this.section = section;
    }

    public void updateAssignedDate(LocalDate assignedDate) {
        this.assignedDate = assignedDate;
    }

    @Override
    public String toString() {
        return "TeachingAssignment{" +
                "assignmentId=" + assignmentId +
                ", teacher=" + teacher.getFullName() +
                ", course=" + course.getCourseName() +
                ", semester=" + semester.getSemesterNumber() +
                ", section='" + section + '\'' +
                ", assignedDate=" + assignedDate +
                '}';
    }
}

