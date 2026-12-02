package com.carboncalc.model;

import com.carboncalc.exceptions.CalculationException;
import com.carboncalc.exceptions.InvalidInputException;

/**
 * Models monthly carbon emissions from consumer shopping, digital usage, and waste recycling.
 * Extends {@link EmissionSource}.
 */
public class LifestyleEmission extends EmissionSource {

    // Emission factors
    private static final double SHOPPING_KG_PER_100_UNITS = 18.5; // per 100 currency units spent on goods/clothing
    private static final double STREAMING_KG_PER_HOUR = 0.055;    // device + network + data center factor
    private static final double BASE_WASTE_KG_PER_MONTH = 26.0;

    private double monthlyShoppingSpend;
    private double dailyDigitalHours;
    private double recyclingRatePercent;

    /**
     * Default constructor.
     */
    public LifestyleEmission() {
        this(0.0, 2.0, 30.0);
    }

    /**
     * Parameterized constructor.
     */
    public LifestyleEmission(double monthlyShoppingSpend, double dailyDigitalHours, double recyclingRatePercent) {
        super("Consumption, Digital & Waste", "Lifestyle & Waste");
        this.monthlyShoppingSpend = monthlyShoppingSpend;
        this.dailyDigitalHours = dailyDigitalHours;
        this.recyclingRatePercent = recyclingRatePercent;
    }

    public double getMonthlyShoppingSpend() {
        return monthlyShoppingSpend;
    }

    public void setMonthlyShoppingSpend(double monthlyShoppingSpend) {
        this.monthlyShoppingSpend = monthlyShoppingSpend;
    }

    public double getDailyDigitalHours() {
        return dailyDigitalHours;
    }

    public void setDailyDigitalHours(double dailyDigitalHours) {
        this.dailyDigitalHours = dailyDigitalHours;
    }

    public double getRecyclingRatePercent() {
        return recyclingRatePercent;
    }

    public void setRecyclingRatePercent(double recyclingRatePercent) {
        this.recyclingRatePercent = recyclingRatePercent;
    }

    @Override
    public void validate() throws InvalidInputException {
        validateNonNegative("Monthly Shopping Spend", monthlyShoppingSpend);
        validateNonNegative("Daily Digital Screen/Streaming (hrs)", dailyDigitalHours);
        if (dailyDigitalHours > 24.0) {
            throw new InvalidInputException("Daily Digital Hours", "Hours per day cannot exceed 24.");
        }
        validatePercentage("Waste Recycling Rate (%)", recyclingRatePercent);
    }

    @Override
    public double calculateMonthlyEmission() throws CalculationException {
        double shoppingCo2 = (monthlyShoppingSpend / 100.0) * SHOPPING_KG_PER_100_UNITS;
        double digitalCo2 = dailyDigitalHours * 30.0 * STREAMING_KG_PER_HOUR;
        // Recycling up to 100% can reduce baseline waste emissions by up to 65%
        double wasteCo2 = BASE_WASTE_KG_PER_MONTH * (1.0 - (0.65 * (recyclingRatePercent / 100.0)));
        return shoppingCo2 + digitalCo2 + wasteCo2;
    }

    @Override
    public String getRecommendation() {
        if (recyclingRatePercent < 50.0) {
            return "Separate paper, plastics, glass, and e-waste to boost recycling above 60%.";
        }
        if (monthlyShoppingSpend > 500.0) {
            return "Buy durable second-hand or repairable goods to lower embodied manufacturing emissions.";
        }
        return "Great conscious consumption! Continue repairing electronics and avoiding single-use plastics.";
    }
}
