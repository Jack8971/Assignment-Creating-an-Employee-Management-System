package ca.sait.ems.exceptions;

/** Thrown when a non-financial field fails validation (name, DOB, position, etc.). */
public class InvalidDataException extends Exception {
    public InvalidDataException(String message) { super(message); }
}
