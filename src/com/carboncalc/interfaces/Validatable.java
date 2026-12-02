package com.carboncalc.interfaces;

import com.carboncalc.exceptions.InvalidInputException;

/**
 * Interface for objects capable of validating their own state before computation.
 */
public interface Validatable {

    /**
     * Validates all input parameters and throws an exception if any value is invalid.
     *
     * @throws InvalidInputException when validation fails
     */
    void validate() throws InvalidInputException;
}
