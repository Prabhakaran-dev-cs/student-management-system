package com.collage.sms.model;

import com.collage.sms.enums.SemesterStatus ;
import java.time.LocalDate ;

public class Semester {

    private final Long semesterId ;
    private int semesterNumber ;
    private String academicYear ;
    private LocalDate startingDate ;
    private LocalDate endingDate ;
    private SemesterStatus semesterStatus ;

    public Semester(int semesterNumber,
                    String academicYear,
                    LocalDate startingDate,
                    LocalDate endingDate,
                    SemesterStatus semesterStatus) {

        this( null , semesterNumber , academicYear ,
                startingDate , endingDate , semesterStatus ) ;
    }

    public Semester(Long semesterId,
                    int semesterNumber,
                    String academicYear,
                    LocalDate startingDate,
                    LocalDate endingDate,
                    SemesterStatus semesterStatus) {

        this.semesterId = semesterId;
        this.semesterNumber = semesterNumber;
        this.academicYear = academicYear;
        this.startingDate = startingDate;
        this.endingDate = endingDate;
        this.semesterStatus = semesterStatus;
    }

    public Long getSemesterId() {
        return semesterId;
    }

    public int getSemesterNumber() {
        return semesterNumber;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public LocalDate getStartingDate() {
        return startingDate;
    }

    public LocalDate getEndingDate() {
        return endingDate;
    }

    public SemesterStatus getSemesterStatus() {
        return semesterStatus;
    }

    public void updateSemesterDates( LocalDate start , LocalDate end ) {

        if( start == null || end == null || end.isBefore( start ) ) {
            throw new IllegalArgumentException("Invalid Date") ;
        }

        this.startingDate = start ;
        this.endingDate = end ;
    }

    public void activate() {

        if( semesterStatus == SemesterStatus.COMPLETED ) {
            throw new IllegalStateException("A completed Status cannot be activated") ;
        }

        this.semesterStatus = SemesterStatus.ACTIVE ;
    }

    public void complete() {

        if( semesterStatus != SemesterStatus.ACTIVE ) {
            throw new IllegalStateException("Only Active Semester can be Completed") ;
        }

        this.semesterStatus = SemesterStatus.COMPLETED ;
    }

    public boolean isEnrollmentOpen() {

        return semesterStatus == SemesterStatus.UPCOMING ;
    }

    @Override
    public String toString() {
        return "Semester{" +
                "semesterId=" + semesterId +
                ", semesterNumber=" + semesterNumber +
                ", academicYear='" + academicYear + '\'' +
                ", startDate=" + startingDate +
                ", endDate=" + endingDate +
                ", status=" + semesterStatus +
                '}';
    }
}
