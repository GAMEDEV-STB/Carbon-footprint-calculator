package com.carboncalc.model;

import com.carboncalc.exceptions.CalculationException;
import com.carboncalc.exceptions.InvalidInputException;

/**
 * Models monthly carbon emissions from personal transport (car, public transit, flights).
 * Extends {@link EmissionSource}.
 */
public class TransportEmission extends EmissionSource {

    public static final String FUEL_PETROL = "Petrol";
    public static final String FUEL_DIESEL = "Diesel";
    public static final String FUEL_HYBRID = "Hybrid";
    public static final String FUEL_ELECTRIC = "Electric";

    // Emission factors (kg CO2e per km or per flight)
    private static final double PETROL_KG_PER_KM = 0.192;
    private static final double DIESEL_KG_PER_KM = 0.171;
    private static final double HYBRID_KG_PER_KM = 0.115;
    private static final double ELECTRIC_KG_PER_KM = 0.053;
    private static final double PUBLIC_TRANSIT_KG_PER_KM = 0.068;
    private static final double SHORT_FLIGHT_KG_EACH = 250.0;
    private static final double LONG_FLIGHT_KG_EACH = 1100.0;

    private double carKmPerMonth;
    private String fuelType;
    private double publicTransitKmPerMonth;
    private int shortFlightsPerYear;
    private int longFlightsPerYear;

    /**
     * Default constructor.
     */
    public TransportEmission() {
        this(0.0, FUEL_PETROL, 0.0, 0, 0);
    }

    /**
     * Parameterized constructor.
     */
    public TransportEmission(double carKmPerMonth, String fuelType,
                             double publicTransitKmPerMonth,
                             int shortFlightsPerYear, int longFlightsPerYear) {
        super("Personal & Public Mobility", "Transportation");
        this.carKmPerMonth = carKmPerMonth;
        this.fuelType = (fuelType == null || fuelType.trim().isEmpty()) ? FUEL_PETROL : fuelType;
        this.publicTransitKmPerMonth = publicTransitKmPerMonth;
        this.shortFlightsPerYear = shortFlightsPerYear;
        this.longFlightsPerYear = longFlightsPerYear;
    }

    public double getCarKmPerMonth() {
        return carKmPerMonth;
    }

    public void setCarKmPerMonth(double carKmPerMonth) {
        this.carKmPerMonth = carKmPerMonth;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public double getPublicTransitKmPerMonth() {
        return publicTransitKmPerMonth;
    }

    public void setPublicTransitKmPerMonth(double publicTransitKmPerMonth) {
        this.publicTransitKmPerMonth = publicTransitKmPerMonth;
    }

    public int getShortFlightsPerYear() {
        return shortFlightsPerYear;
    }

    public void setShortFlightsPerYear(int shortFlightsPerYear) {
        this.shortFlightsPerYear = shortFlightsPerYear;
    }

    public int getLongFlightsPerYear() {
        return longFlightsPerYear;
    }

    public void setLongFlightsPerYear(int longFlightsPerYear) {
        this.longFlightsPerYear = longFlightsPerYear;
    }

    private double getCarFactor() throws CalculationException {
        if (FUEL_PETROL.equalsIgnoreCase(fuelType)) {
            return PETROL_KG_PER_KM;
        } else if (FUEL_DIESEL.equalsIgnoreCase(fuelType)) {
            return DIESEL_KG_PER_KM;
        } else if (FUEL_HYBRID.equalsIgnoreCase(fuelType)) {
            return HYBRID_KG_PER_KM;
        } else if (FUEL_ELECTRIC.equalsIgnoreCase(fuelType)) {
            return ELECTRIC_KG_PER_KM;
        }
        throw new CalculationException("Unsupported fuel type: " + fuelType);
    }

    @Override
    public void validate() throws InvalidInputException {
        validateNonNegative("Monthly Car Distance (km)", carKmPerMonth);
        validateNonNegative("Monthly Public Transit (km)", publicTransitKmPerMonth);
        validateNonNegative("Short-Haul Flights / Year", shortFlightsPerYear);
        validateNonNegative("Long-Haul Flights / Year", longFlightsPerYear);

        if (carKmPerMonth > 50000) {
            throw new InvalidInputException("Monthly Car Distance (km)", "Exceeds realistic monthly limit (50,000 km).");
        }
        if (shortFlightsPerYear > 200 || longFlightsPerYear > 100) {
            throw new InvalidInputException("Annual Flights", "Flight count exceeds realistic annual bounds.");
        }
    }

    @Override
    public double calculateMonthlyEmission() throws CalculationException {
        double carEmissions = carKmPerMonth * getCarFactor();
        double transitEmissions = publicTransitKmPerMonth * PUBLIC_TRANSIT_KG_PER_KM;
        double monthlyFlightEmissions = ((shortFlightsPerYear * SHORT_FLIGHT_KG_EACH)
                + (longFlightsPerYear * LONG_FLIGHT_KG_EACH)) / MONTHS_PER_YEAR;
        return carEmissions + transitEmissions + monthlyFlightEmissions;
    }

    @Override
    public String getRecommendation() {
        if (longFlightsPerYear >= 2 || shortFlightsPerYear >= 4) {
            return "Replace short-haul flights with rail travel and bundle long-haul trips where possible.";
        }
        if (carKmPerMonth > 600 && (FUEL_PETROL.equalsIgnoreCase(fuelType) || FUEL_DIESEL.equalsIgnoreCase(fuelType))) {
            return "Carpooling twice a week or shifting to public transit/EV can cut transport emissions by 30-60%.";
        }
        if (carKmPerMonth > 0) {
            return "Maintain optimal tire pressure and combine errands to reduce fuel burn.";
        }
        return "Great low-carbon commuting habits! Keep prioritizing walking, cycling, and public transit.";
    }
}
