package com.carboncalc.exceptions;

/**
 * Custom checked exception thrown when user-entered data for carbon footprint
 * calculation is non-numeric, negative, or outside valid bounds.
 */
public class InvalidInputException extends Exception {

    private static final long serialVersionUID = 1L;
    private final String fieldName;

    public InvalidInputException(String message) {
        super(message);
        this.fieldName = "General";
    }

    public InvalidInputException(String fieldName, String message) {
        super(fieldName + ": " + message);
        this.fieldName = fieldName;
    }

    public InvalidInputException(String fieldName, String message, Throwable cause) {
        super(fieldName + ": " + message, cause);
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}
