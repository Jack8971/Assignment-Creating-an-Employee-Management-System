package ca.sait.ems.model;

import ca.sait.ems.exceptions.InvalidDataException;
import ca.sait.ems.exceptions.InvalidSalaryException;
import java.time.LocalDate;

/** Part-time employee paid hourly. */
public class PartTimeEmployee extends Employee {

    private double hourlyRate;
    private double hoursWorked;

    public PartTimeEmployee(String firstName, String lastName, LocalDate dob,
                            String id, String position, Department department,
                            double hourlyRate, double hoursWorked)
            throws InvalidDataException, InvalidSalaryException {
        super(firstName, lastName, dob, id, position, department);
        setHourlyRate(hourlyRate);
        setHoursWorked(hoursWorked);
    }

    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double rate) throws InvalidSalaryException {
        if (!Double.isFinite(rate) || rate < 15.00)  { // 2026 Alberta minimum wage floor used for the demo
            throw new InvalidSalaryException("Invalid hourly rate: " + rate);
        }
        this.hourlyRate = rate;
    }

    public double getHoursWorked() { return hoursWorked; }
    public void setHoursWorked(double hours) throws InvalidDataException {
        if (!Double.isFinite(hours) || hours < 0 || hours > 80) {
            throw new InvalidDataException("Hours per period must be between 0 and 80.");
        }
        this.hoursWorked = hours;
    }
    // Payroll employees must be full-time.
    @Override
    public void setDepartment(Department department)
            throws InvalidDataException {

        if (department == Department.PAYROLL) {
            throw new InvalidDataException(
                "Payroll employees must be full-time.");
        }

        super.setDepartment(department);
    }

    @Override
    public double calculatePay() {
        return hourlyRate * hoursWorked;
    }

    @Override
    public String reportToManager() {
        return getFirstName() + " (part-time) logs " + hoursWorked + " hours to "
                + (getManager() == null ? "CEO" : getManager().getFirstName());
    }
}
