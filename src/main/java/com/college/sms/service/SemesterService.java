package com.college.sms.service;

import com.college.sms.dao.SemesterDAO;
import com.college.sms.enums.SemesterStatus;
import com.college.sms.model.Semester;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class SemesterService {

    private final SemesterDAO semesterDAO;

    public SemesterService(SemesterDAO semesterDAO) {
        this.semesterDAO = Objects.requireNonNull(semesterDAO);
    }

    public Semester createSemester(Semester semester) {

        validateSemester(semester);

        ensureNoConflict(semester, null);
        Semester normalized = new Semester(
                semester.getSemesterNumber(),
                semester.getAcademicYear().trim(),
                semester.getStartingDate(),
                semester.getEndingDate(),
                semester.getSemesterStatus()
        );

        return semesterDAO.save(normalized);
    }

    public Optional<Semester> getSemesterById(long semesterId) {

        validateId(semesterId);

        return semesterDAO.findById(semesterId);
    }

    public List<Semester> getAllSemesters() {
        return semesterDAO.findAll();
    }

    public List<Semester> getSemestersByAcademicYear(
            String academicYear) {

        validateRequired(academicYear, "Academic year");

        return semesterDAO.findByAcademicYear(academicYear.trim());
    }

    public Optional<Semester> getActiveSemester() {
        return semesterDAO.findActiveSemester();
    }

    public boolean updateSemester(Semester semester) {

        validateSemester(semester);

        if (semester.getSemesterId() == null ||
                semester.getSemesterId() <= 0) {
            throw new IllegalArgumentException(
                    "Valid semester ID is required"
            );
        }

        semesterDAO.findById(semester.getSemesterId())
                .orElseThrow(() -> new IllegalStateException(
                        "Semester does not exist"
                ));

        ensureNoConflict(semester, semester.getSemesterId());
        Semester normalized = new Semester(
                semester.getSemesterId(),
                semester.getSemesterNumber(),
                semester.getAcademicYear().trim(),
                semester.getStartingDate(),
                semester.getEndingDate(),
                semester.getSemesterStatus()
        );

        return semesterDAO.update(normalized);
    }

    // One record per number and academic year, and only one ACTIVE semester
    private void ensureNoConflict(Semester semester, Long ownId) {
        boolean duplicate = semesterDAO
                .findByAcademicYear(semester.getAcademicYear().trim())
                .stream()
                .anyMatch(other ->
                        other.getSemesterNumber() == semester.getSemesterNumber()
                                && !other.getSemesterId().equals(ownId));
        if (duplicate) {
            throw new IllegalStateException(
                    "This semester already exists for the academic year"
            );
        }
        if (semester.getSemesterStatus() == SemesterStatus.ACTIVE
                && semesterDAO.findActiveSemester()
                .filter(active -> !active.getSemesterId().equals(ownId))
                .isPresent()) {
            throw new IllegalStateException(
                    "Another semester is already ACTIVE"
            );
        }
    }

    private void validateSemester(Semester semester) {

        if (semester == null) {
            throw new IllegalArgumentException(
                    "Semester cannot be null"
            );
        }

        if (semester.getSemesterNumber() <= 0) {
            throw new IllegalArgumentException(
                    "Semester number must be greater than zero"
            );
        }

        validateRequired(
                semester.getAcademicYear(),
                "Academic year"
        );

        if (semester.getStartingDate() == null ||
                semester.getEndingDate() == null) {
            throw new IllegalArgumentException(
                    "Semester dates are required"
            );
        }

        if (semester.getEndingDate().isBefore(
                semester.getStartingDate())) {
            throw new IllegalArgumentException(
                    "Ending date cannot be before starting date"
            );
        }

        if (semester.getSemesterStatus() == null) {
            throw new IllegalArgumentException(
                    "Semester status is required"
            );
        }
    }

    private void validateRequired(String value, String field) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    field + " cannot be empty"
            );
        }
    }

    private void validateId(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid semester ID");
        }
    }
}