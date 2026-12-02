package com.carboncalc.model;

import com.carboncalc.exceptions.CalculationException;
import com.carboncalc.exceptions.InvalidInputException;
import com.carboncalc.interfaces.CarbonCalculable;
import com.carboncalc.interfaces.Reportable;
import com.carboncalc.interfaces.Validatable;

/**
 * Abstract base class representing any source of carbon emissions.
 * Demonstrates abstraction, inheritance, constructors, method overriding,
 * and shared validation methods.
 */
public abstract class EmissionSource implements CarbonCalculable, Validatable, Reportable {

    protected static final double MONTHS_PER_YEAR = 12.0;

    private String sourceLabel;
    private String categoryName;

    /**
     * Default constructor using constructor chaining.
     */
    public EmissionSource() {
        this("Unnamed Source", "General");
    }

    /**
     * Parameterized constructor.
     *
     * @param sourceLabel  descriptive label for the source
     * @param categoryName display category name
     */
    public EmissionSource(String sourceLabel, String categoryName) {
        this.sourceLabel = sourceLabel;
        this.categoryName = categoryName;
    }

    public String getSourceLabel() {
        return sourceLabel;
    }

    public void setSourceLabel(String sourceLabel) {
        this.sourceLabel = sourceLabel;
    }

    @Override
    public String getCategoryName() {
        return categoryName;
    }

    protected void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * Reusable validation helper for non-negative numeric values.
     */
    protected void validateNonNegative(String fieldName, double value) throws InvalidInputException {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new InvalidInputException(fieldName, "Value must be a valid finite number.");
        }
        if (value < 0) {
            throw new InvalidInputException(fieldName, "Value cannot be negative.");
        }
    }

    /**
     * Reusable validation helper for percentage fields (0 to 100).
     */
    protected void validatePercentage(String fieldName, double percentage) throws InvalidInputException {
        validateNonNegative(fieldName, percentage);
        if (percentage > 100.0) {
            throw new InvalidInputException(fieldName, "Percentage must be between 0 and 100.");
        }
    }

    /**
     * Concrete implementation shared by all subclasses: annual emission = monthly * 12.
     */
    @Override
    public double calculateAnnualEmission() throws CalculationException {
        return calculateMonthlyEmission() * MONTHS_PER_YEAR;
    }

    /**
     * Default formatted summary line using polymorphic calls to subclass methods.
     */
    @Override
    public String toReportSummary() {
        try {
            double monthly = calculateMonthlyEmission();
            double annual = calculateAnnualEmission();
            return String.format("%-16s | Monthly: %8.2f kg CO2e | Annual: %9.2f kg CO2e | Tip: %s",
                    getCategoryName(), monthly, annual, getRecommendation());
        } catch (CalculationException e) {
            return getCategoryName() + " | Calculation Error: " + e.getMessage();
        }
    }
}
