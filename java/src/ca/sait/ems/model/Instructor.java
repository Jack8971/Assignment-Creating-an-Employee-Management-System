package ca.sait.ems.model;

import ca.sait.ems.exceptions.InvalidDataException;
import ca.sait.ems.exceptions.InvalidSalaryException;
import java.time.LocalDate;

/**
 * Instructors are a sibling of FullTime/PartTime because the brief allows
 * either, and they carry their own employmentType to record which.
 */
public class Instructor extends Employee {

    private final EmploymentType employmentType;
    private String courseCode;
    private double rate; // interpreted as annual salary if FT, hourly if PT

    public Instructor(String firstName, String lastName, LocalDate dob,
                      String id, String position, Department department,
                      EmploymentType type, String courseCode, double rate)
            throws InvalidDataException, InvalidSalaryException {
        super(firstName, lastName, dob, id, position, department);
        if (type == null) {
            throw new InvalidDataException("Instructor employment type is required.");
        }
        if (rate < 0) {
            throw new InvalidSalaryException("Instructor rate cannot be negative.");
        }
        this.employmentType = type;
        this.courseCode = courseCode;
        this.rate = rate;
    }

    public EmploymentType getEmploymentType() { return employmentType; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String code) { this.courseCode = code; }
    public double getRate() { return rate; }

    @Override
    public double calculatePay() {
        if (employmentType == EmploymentType.FULL_TIME) {
            return rate / 26.0; // bi-weekly
        }
        return rate * 30.0; // part-time: hourly * 30h default per period
    }

    @Override
    public String reportToManager() {
        return "Instructor " + getFirstName() + " (" + employmentType + ") teaching "
                + courseCode + " reports to "
                + (getManager() == null ? "Department Head" : getManager().getFirstName());
    }
}