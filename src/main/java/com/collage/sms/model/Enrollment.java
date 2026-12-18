package com.collage.sms.model;

import java.time.LocalDate;
import com.collage.sms.enums.EnrollmentStatus ;

public class Enrollment {

    private final Long enrollmentId ;
    private Student student ;
    private Course course ;
    private  Semester semester ;
    private LocalDate enrollmentDate ;
    private String section ;
    private EnrollmentStatus enrollmentStatus ;

    public Enrollment(Student student,
                      Course course,
                      Semester semester,
                      LocalDate enrollmentDate,
                      String section,
                      EnrollmentStatus enrollmentStatus) {

        this( null , student , course , semester ,
                enrollmentDate , section , enrollmentStatus ) ;
    }

    public Enrollment(Long enrollmentId,
                      Student student,
                      Course course,
                      Semester semester,
                      LocalDate enrollmentDate,
                      String section,
                      EnrollmentStatus enrollmentStatus) {

        this.enrollmentId = enrollmentId;
        this.student = student;
        this.course = course;
        this.semester = semester;
        this.enrollmentDate = enrollmentDate;
        this.section = section;
        this.enrollmentStatus = enrollmentStatus;
    }

    public Long getEnrollmentId() {
        return enrollmentId;
    }

    public Student getStudent() {
        return student;
    }

    public Course getCourse() {
        return course;
    }

    public Semester getSemester() {
        return semester;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public String getSection() {
        return section;
    }

    public EnrollmentStatus getEnrollmentStatus() {
        return enrollmentStatus;
    }

    // Lifecycle methods
    public void complete() {
        if (enrollmentStatus != EnrollmentStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active enrollment can be completed"
            );
        }

        this.enrollmentStatus = EnrollmentStatus.COMPLETED;
    }

    public void drop() {
        if (enrollmentStatus != EnrollmentStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active enrollment can be dropped"
            );
        }

        this.enrollmentStatus = EnrollmentStatus.DROPPED;
    }

    public void cancel() {
        if (enrollmentStatus != EnrollmentStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active enrollment can be cancelled"
            );
        }

        this.enrollmentStatus = EnrollmentStatus.CANCELLED;
    }

    @Override
    public String toString() {
        return "Enrollment{" +
                "enrollmentId=" + enrollmentId +
                ", student=" + student.getFullName() +
                ", course=" + course.getCourseName() +
                ", semester=" + semester.getSemesterNumber() +
                ", enrollmentDate=" + enrollmentDate +
                ", section='" + section + '\'' +
                ", status=" + enrollmentStatus +
                '}';
    }
}
