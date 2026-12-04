package ca.sait.ems.model;

import ca.sait.ems.exceptions.InvalidDataException;
import ca.sait.ems.exceptions.InvalidSalaryException;
import java.time.LocalDate;

/**
 * A part-time (sessional) instructor. Inherits hourly pay from
 * PartTimeEmployee and takes on the course-teaching role by implementing
 * Instructable, so a sessional's pay formula is shared with every other
 * part-time employee without any duplicate logic.
 */
public class PartTimeInstructor extends PartTimeEmployee implements Instructable {

    private String courseCode;

    public PartTimeInstructor(String firstName, String lastName, LocalDate dob,
                              String id, String position, Department department,
                              double hourlyRate, double hoursWorked,
                              String courseCode)
            throws InvalidDataException, InvalidSalaryException {
        super(firstName, lastName, dob, id, position, department,
                hourlyRate, hoursWorked);
        this.courseCode = courseCode;
    }

    @Override public String getCourseCode() { return courseCode; }
    @Override public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    @Override
    public String reportToManager() {
        return "Part-time instructor " + getFirstName() + " teaching "
                + courseCode + " reports to "
                + (getManager() == null ? "Department Head" : getManager().getFirstName());
    }
}
