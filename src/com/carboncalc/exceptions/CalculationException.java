package com.carboncalc.exceptions;

/**
 * Custom checked exception thrown when an error occurs during emission
 * computation or report export.
 */
public class CalculationException extends Exception {

    private static final long serialVersionUID = 1L;

    public CalculationException(String message) {
        super(message);
    }

    public CalculationException(String message, Throwable cause) {
        super(message, cause);
    }
}
