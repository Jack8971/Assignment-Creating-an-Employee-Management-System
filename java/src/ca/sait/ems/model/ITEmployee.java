package ca.sait.ems.model;

import ca.sait.ems.exceptions.InvalidDataException;
import ca.sait.ems.exceptions.InvalidSalaryException;
import java.time.LocalDate;

public class ITEmployee extends FullTimeEmployee {

    private String specialization; // e.g. "Network", "Help Desk"

    public ITEmployee(String firstName, String lastName, LocalDate dob,
                      String id, String position, double annualSalary,
                      String specialization)
            throws InvalidDataException, InvalidSalaryException {
        super(firstName, lastName, dob, id, position, Department.IT, annualSalary);
        this.specialization = specialization;
    }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String s) { this.specialization = s; }

    @Override
    public String reportToManager() {
        return "IT staff " + getFirstName() + " (" + specialization
                + ") files tickets to "
                + (getManager() == null ? "IT Director" : getManager().getFirstName());
    }
}
