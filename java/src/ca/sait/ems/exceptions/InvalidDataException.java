package ca.sait.ems.exceptions;

/** Thrown when non-financial field fails validation */
public class InvalidDataException extends Exception {
    public InvalidDataException(String message) { super(message); }
}
