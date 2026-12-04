package ca.sait.ems.exceptions;

/**
 * Thrown when a salary or hourly rate fails validation. Kept separate from
 * InvalidDataException so Main can catch salary problems specifically.
 */
public class InvalidSalaryException extends Exception {
    public InvalidSalaryException(String message) { super(message); }
}
