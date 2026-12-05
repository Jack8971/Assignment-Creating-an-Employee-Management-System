package ca.sait.ems.model;

import ca.sait.ems.exceptions.InvalidDataException;
import ca.sait.ems.exceptions.InvalidSalaryException;
import java.time.LocalDate;

/**
 * Full-time salaried employee. Demonstrates:
 *  - INHERITANCE (extends Employee)
 *  - STATIC BINDING via overloaded getPaid() methods
 *  - DYNAMIC BINDING via the overridden reportToManager() / calculatePay()
 */
public class FullTimeEmployee extends Employee {

    private static final int PAY_PERIODS_PER_YEAR = 26; // bi-weekly
    private double annualSalary;

    public FullTimeEmployee(String firstName, String lastName, LocalDate dob,
                            String id, String position, Department department,
                            double annualSalary)
            throws InvalidDataException, InvalidSalaryException {
        super(firstName, lastName, dob, id, position, department);
        setAnnualSalary(annualSalary);
    }

    public double getAnnualSalary() { return annualSalary; }
    public void setAnnualSalary(double salary) throws InvalidSalaryException {
        if (!Double.isFinite(salary) || salary < 0) {
            throw new InvalidSalaryException("Annual salary must be a valid non-negative number: " + salary);
}
        if (salary > 1_000_000) {
            throw new InvalidSalaryException("Annual salary seems unrealistic: " + salary);
        }
        this.annualSalary = salary;
    }

    @Override
    public double calculatePay() {
        // Dynamic dispatch target.
        return annualSalary / PAY_PERIODS_PER_YEAR;
    }

    @Override
    public String reportToManager() {
        return getFirstName() + " (full-time) submits timesheet and status to "
                + (getManager() == null ? "CEO" : getManager().getFirstName());
    }

    // ---- STATIC BINDING: three overloads of getPaid() ----
    // The compiler picks which overload to call based on the argument types
    // at the call site. This is compile-time (static) binding.

    public double getPaid() {
        return calculatePay();
    }

    public double getPaid(double bonus) {
        return calculatePay() + bonus;
    }

    public double getPaid(double bonus, int extraPeriods) {
        return calculatePay() * (1 + extraPeriods) + bonus;
    }
}
