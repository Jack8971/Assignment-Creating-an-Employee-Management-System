package ca.sait.ems.model;

import ca.sait.ems.exceptions.InvalidDataException;
import java.time.LocalDate;
import java.time.Period;

/**
 * Abstract base class for everyone the Employee Management System tracks.
 * Demonstrates ABSTRACTION (abstract class + abstract methods) and
 * ENCAPSULATION (all fields private, accessed through validated setters).
 */
public abstract class Employee {

    // All fields are private so no outside class can bypass validation.
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private final String employeeId; // ID never changes once assigned
    private String currentPosition;
    private Department department;
    private Manager manager; // supervisor association; may be null for the CEO

    protected Employee(String firstName, String lastName, LocalDate dateOfBirth,
                       String employeeId, String currentPosition, Department department)
            throws InvalidDataException {
        // Delegate to setters so the same validation runs for construction
        // and for later updates. The ID is final, so we validate it inline.
        if (employeeId == null || employeeId.isBlank()) {
            throw new InvalidDataException("Employee ID cannot be blank.");
        }
        this.employeeId = employeeId;
        setFirstName(firstName);
        setLastName(lastName);
        setDateOfBirth(dateOfBirth);
        setCurrentPosition(currentPosition);
        setDepartment(department);
    }

    // ---------- Getters and setters (encapsulation) ----------

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) throws InvalidDataException {
        if (firstName == null || firstName.isBlank()) {
            throw new InvalidDataException("First name cannot be blank.");
        }
        this.firstName = firstName;
    }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) throws InvalidDataException {
        if (lastName == null || lastName.isBlank()) {
            throw new InvalidDataException("Last name cannot be blank.");
        }
        this.lastName = lastName;
    }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dob) throws InvalidDataException {
        if (dob == null || dob.isAfter(LocalDate.now())) {
            throw new InvalidDataException("Date of birth must be a past date.");
        }
        int age = Period.between(dob, LocalDate.now()).getYears();
        if (age < 16 || age > 100) {
            throw new InvalidDataException("Employee age must be between 16 and 100.");
        }
        this.dateOfBirth = dob;
    }

    public String getEmployeeId() { return employeeId; }

    public String getCurrentPosition() { return currentPosition; }
    public void setCurrentPosition(String position) throws InvalidDataException {
        if (position == null || position.isBlank()) {
            throw new InvalidDataException("Current position cannot be blank.");
        }
        this.currentPosition = position;
    }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) throws InvalidDataException {
        if (department == null) {
            throw new InvalidDataException("Department cannot be null.");
        }
        this.department = department;
    }

    public Manager getManager() { return manager; }
    public void setManager(Manager manager) { this.manager = manager; }

    // ---------- Abstract methods (abstraction + dynamic binding) ----------

    /** Each subclass defines its own pay formula. */
    public abstract double calculatePay();

    /** Each subclass defines how it reports in. Dynamic dispatch picks the right one. */
    public abstract String reportToManager();

    // ---------- Polymorphism: toString is overridden where useful ----------

    @Override
    public String toString() {
        return String.format("%s %s [%s] - %s, %s",
                firstName, lastName, employeeId, currentPosition, department);
    }
}
