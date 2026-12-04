package ca.sait.ems.model;

import ca.sait.ems.exceptions.InvalidDataException;
import ca.sait.ems.exceptions.InvalidSalaryException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manager is itself an employee (so inheritance) and is also the other end of
 * the manager association (so composition over a list of direct reports).
 */
public class Manager extends FullTimeEmployee {

    private final List<Employee> directReports = new ArrayList<>();

    public Manager(String firstName, String lastName, LocalDate dob,
                   String id, String position, Department department,
                   double annualSalary)
            throws InvalidDataException, InvalidSalaryException {
        super(firstName, lastName, dob, id, position, department, annualSalary);
    }

    public void addReport(Employee e) {
        if (e == null || e == this) return;
        directReports.add(e);
        e.setManager(this); // keep both ends of the association in sync
    }

    public void removeReport(Employee e) {
        if (directReports.remove(e)) {
            e.setManager(null);
        }
    }

    public List<Employee> getDirectReports() {
        return Collections.unmodifiableList(directReports);
    }

    @Override
    public String reportToManager() {
        return "Manager " + getFirstName() + " (" + directReports.size()
                + " reports) escalates to "
                + (getManager() == null ? "Executive" : getManager().getFirstName());
    }
}
