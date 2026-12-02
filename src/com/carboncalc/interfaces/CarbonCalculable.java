package com.carboncalc.interfaces;

import com.carboncalc.exceptions.CalculationException;

/**
 * Interface defining carbon emission calculation contract for any emission source.
 */
public interface CarbonCalculable {

    /**
     * Calculates monthly CO2 equivalent emissions in kilograms (kg CO2e).
     *
     * @return monthly emissions in kg CO2e
     * @throws CalculationException if calculation fails
     */
    double calculateMonthlyEmission() throws CalculationException;

    /**
     * Calculates annual CO2 equivalent emissions in kilograms (kg CO2e).
     *
     * @return annual emissions in kg CO2e
     * @throws CalculationException if calculation fails
     */
    double calculateAnnualEmission() throws CalculationException;

    /**
     * Returns the display name of the emission category.
     *
     * @return category name
     */
    String getCategoryName();
}
