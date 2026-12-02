package com.carboncalc.model;

import com.carboncalc.exceptions.CalculationException;
import com.carboncalc.exceptions.InvalidInputException;

/**
 * Models monthly carbon emissions from household electricity and cooking/heating gas.
 * Extends {@link EmissionSource}.
 */
public class HomeEnergyEmission extends EmissionSource {

    // Grid & fuel emission factors
    private static final double ELECTRICITY_KG_PER_KWH = 0.708; // Grid average factor
    private static final double LPG_KG_PER_CYLINDER = 42.5;     // ~14.2 kg LPG cylinder burned -> CO2e
    private static final double NATURAL_GAS_KG_PER_M3 = 2.02;

    private double monthlyElectricityKwh;
    private double lpgCylindersPerMonth;
    private double naturalGasM3PerMonth;
    private double renewableEnergyPercent;
    private int householdMembers;

    /**
     * Default constructor.
     */
    public HomeEnergyEmission() {
        this(0.0, 0.0, 0.0, 0.0, 1);
    }

    /**
     * Parameterized constructor.
     */
    public HomeEnergyEmission(double monthlyElectricityKwh, double lpgCylindersPerMonth,
                              double naturalGasM3PerMonth, double renewableEnergyPercent,
                              int householdMembers) {
        super("Residential Power & Heating", "Home Energy");
        this.monthlyElectricityKwh = monthlyElectricityKwh;
        this.lpgCylindersPerMonth = lpgCylindersPerMonth;
        this.naturalGasM3PerMonth = naturalGasM3PerMonth;
        this.renewableEnergyPercent = renewableEnergyPercent;
        this.householdMembers = householdMembers;
    }

    public double getMonthlyElectricityKwh() {
        return monthlyElectricityKwh;
    }

    public void setMonthlyElectricityKwh(double monthlyElectricityKwh) {
        this.monthlyElectricityKwh = monthlyElectricityKwh;
    }

    public double getLpgCylindersPerMonth() {
        return lpgCylindersPerMonth;
    }

    public void setLpgCylindersPerMonth(double lpgCylindersPerMonth) {
        this.lpgCylindersPerMonth = lpgCylindersPerMonth;
    }

    public double getNaturalGasM3PerMonth() {
        return naturalGasM3PerMonth;
    }

    public void setNaturalGasM3PerMonth(double naturalGasM3PerMonth) {
        this.naturalGasM3PerMonth = naturalGasM3PerMonth;
    }

    public double getRenewableEnergyPercent() {
        return renewableEnergyPercent;
    }

    public void setRenewableEnergyPercent(double renewableEnergyPercent) {
        this.renewableEnergyPercent = renewableEnergyPercent;
    }

    public int getHouseholdMembers() {
        return householdMembers;
    }

    public void setHouseholdMembers(int householdMembers) {
        this.householdMembers = householdMembers;
    }

    @Override
    public void validate() throws InvalidInputException {
        validateNonNegative("Monthly Electricity (kWh)", monthlyElectricityKwh);
        validateNonNegative("LPG Cylinders / Month", lpgCylindersPerMonth);
        validateNonNegative("Natural Gas (m3 / Month)", naturalGasM3PerMonth);
        validatePercentage("Renewable Energy Share (%)", renewableEnergyPercent);

        if (householdMembers < 1 || householdMembers > 50) {
            throw new InvalidInputException("Household Size", "Household members must be between 1 and 50.");
        }
    }

    @Override
    public double calculateMonthlyEmission() throws CalculationException {
        if (householdMembers <= 0) {
            throw new CalculationException("Household members must be at least 1.");
        }
        double effectiveGridFactor = ELECTRICITY_KG_PER_KWH * (1.0 - (renewableEnergyPercent / 100.0));
        double electricityCo2 = monthlyElectricityKwh * effectiveGridFactor;
        double lpgCo2 = lpgCylindersPerMonth * LPG_KG_PER_CYLINDER;
        double gasCo2 = naturalGasM3PerMonth * NATURAL_GAS_KG_PER_M3;

        // Per-person share of household energy consumption
        return (electricityCo2 + lpgCo2 + gasCo2) / householdMembers;
    }

    @Override
    public String getRecommendation() {
        if (renewableEnergyPercent < 25.0 && monthlyElectricityKwh > 200.0) {
            return "Switch to LED lighting, inverter appliances, or rooftop solar/green power tariffs.";
        }
        if (lpgCylindersPerMonth > 1.5 || naturalGasM3PerMonth > 40.0) {
            return "Using induction cooking and proper insulation lowers household thermal fuel emissions.";
        }
        return "Good energy efficiency! Unplug idle electronics and keep AC thermostats around 24-25 C.";
    }
}
