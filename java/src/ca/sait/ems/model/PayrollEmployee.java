package ca.sait.ems.model;

import ca.sait.ems.exceptions.InvalidDataException;
import ca.sait.ems.exceptions.InvalidSalaryException;
import java.time.LocalDate;

/**
 * Payroll employees MUST be full-time, so the class is a subclass of
 * FullTimeEmployee. The compiler now enforces the rule at construction time.
 */
public class PayrollEmployee extends FullTimeEmployee {

    public PayrollEmployee(String firstName, String lastName, LocalDate dob,
                           String id, String position, double annualSalary)
            throws InvalidDataException, InvalidSalaryException {
        // Department is fixed by the type, so the caller never passes it.
        super(firstName, lastName, dob, id, position, Department.PAYROLL, annualSalary);
    }

    @Override
    public String reportToManager() {
        return "Payroll officer " + getFirstName() + " delivers bi-weekly run to "
                + (getManager() == null ? "Finance Director" : getManager().getFirstName());
    }
}
