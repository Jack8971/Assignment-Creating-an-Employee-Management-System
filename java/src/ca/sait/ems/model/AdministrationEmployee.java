package ca.sait.ems.model;

import ca.sait.ems.exceptions.InvalidDataException;
import ca.sait.ems.exceptions.InvalidSalaryException;
import java.time.LocalDate;

public class AdministrationEmployee extends FullTimeEmployee {

    private String officeLocation;

    public AdministrationEmployee(String firstName, String lastName, LocalDate dob,
                                  String id, String position, double annualSalary,
                                  String officeLocation)
            throws InvalidDataException, InvalidSalaryException {
        super(firstName, lastName, dob, id, position,
                Department.ADMINISTRATION, annualSalary);
        this.officeLocation = officeLocation;
    }

    public String getOfficeLocation() { return officeLocation; }
    public void setOfficeLocation(String s) { this.officeLocation = s; }

    @Override
    public String reportToManager() {
        return "Admin " + getFirstName() + " at " + officeLocation
                + " reports daily to "
                + (getManager() == null ? "Dean" : getManager().getFirstName());
    }
}
