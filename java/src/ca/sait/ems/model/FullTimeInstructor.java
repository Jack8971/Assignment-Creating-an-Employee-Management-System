package ca.sait.ems.model;

import ca.sait.ems.exceptions.InvalidDataException;
import ca.sait.ems.exceptions.InvalidSalaryException;
import java.time.LocalDate;

/**
 * A full-time instructor. Inherits salary-based pay from FullTimeEmployee and
 * takes on the course-teaching role by implementing Instructable. Because the
 * class extends FullTimeEmployee, the compiler guarantees that every
 * FullTimeInstructor really is a full-time employee — matching the brief's
 * "instructors may be full-time or part-time" without using a runtime enum.
 */
public class FullTimeInstructor extends FullTimeEmployee implements Instructable {

    private String courseCode;

    public FullTimeInstructor(String firstName, String lastName, LocalDate dob,
                              String id, String position, Department department,
                              double annualSalary, String courseCode)
            throws InvalidDataException, InvalidSalaryException {
        super(firstName, lastName, dob, id, position, department, annualSalary);
        this.courseCode = courseCode;
    }

    @Override public String getCourseCode() { return courseCode; }
    @Override public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    @Override
    public String reportToManager() {
        return "Full-time instructor " + getFirstName() + " teaching "
                + courseCode + " reports to "
                + (getManager() == null ? "Department Head" : getManager().getFirstName());
    }
}
