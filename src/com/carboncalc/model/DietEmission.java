package com.carboncalc.model;

import com.carboncalc.exceptions.CalculationException;
import com.carboncalc.exceptions.InvalidInputException;

/**
 * Models monthly carbon emissions from food choices, local sourcing, and food waste.
 * Extends {@link EmissionSource}.
 */
public class DietEmission extends EmissionSource {

    public static final String DIET_VEGAN = "Vegan";
    public static final String DIET_VEGETARIAN = "Vegetarian";
    public static final String DIET_BALANCED = "Balanced (Moderate Meat)";
    public static final String DIET_MEAT_HEAVY = "Meat-Heavy";

    // Monthly base kg CO2e per person by dietary pattern
    private static final double VEGAN_MONTHLY_KG = 85.0;
    private static final double VEGETARIAN_MONTHLY_KG = 118.0;
    private static final double BALANCED_MONTHLY_KG = 175.0;
    private static final double MEAT_HEAVY_MONTHLY_KG = 275.0;

    private String dietType;
    private double localFoodPercent;
    private double foodWastePercent;

    /**
     * Default constructor.
     */
    public DietEmission() {
        this(DIET_BALANCED, 30.0, 10.0);
    }

    /**
     * Parameterized constructor.
     */
    public DietEmission(String dietType, double localFoodPercent, double foodWastePercent) {
        super("Food & Dietary Habits", "Diet & Food");
        this.dietType = (dietType == null || dietType.trim().isEmpty()) ? DIET_BALANCED : dietType;
        this.localFoodPercent = localFoodPercent;
        this.foodWastePercent = foodWastePercent;
    }

    public String getDietType() {
        return dietType;
    }

    public void setDietType(String dietType) {
        this.dietType = dietType;
    }

    public double getLocalFoodPercent() {
        return localFoodPercent;
    }

    public void setLocalFoodPercent(double localFoodPercent) {
        this.localFoodPercent = localFoodPercent;
    }

    public double getFoodWastePercent() {
        return foodWastePercent;
    }

    public void setFoodWastePercent(double foodWastePercent) {
        this.foodWastePercent = foodWastePercent;
    }

    private double getBaseDietEmission() throws CalculationException {
        if (DIET_VEGAN.equalsIgnoreCase(dietType)) {
            return VEGAN_MONTHLY_KG;
        } else if (DIET_VEGETARIAN.equalsIgnoreCase(dietType)) {
            return VEGETARIAN_MONTHLY_KG;
        } else if (DIET_BALANCED.equalsIgnoreCase(dietType)) {
            return BALANCED_MONTHLY_KG;
        } else if (DIET_MEAT_HEAVY.equalsIgnoreCase(dietType)) {
            return MEAT_HEAVY_MONTHLY_KG;
        }
        throw new CalculationException("Unknown diet type: " + dietType);
    }

    @Override
    public void validate() throws InvalidInputException {
        validatePercentage("Local/Seasonal Food (%)", localFoodPercent);
        validatePercentage("Estimated Food Waste (%)", foodWastePercent);
    }

    @Override
    public double calculateMonthlyEmission() throws CalculationException {
        double base = getBaseDietEmission();
        // Up to 12% reduction from buying local/seasonal produce
        double localDiscount = 1.0 - (0.12 * (localFoodPercent / 100.0));
        // Food waste adds proportional upstream + landfill methane impact
        double wasteMultiplier = 1.0 + (foodWastePercent / 100.0);
        return base * localDiscount * wasteMultiplier;
    }

    @Override
    public String getRecommendation() {
        if (DIET_MEAT_HEAVY.equalsIgnoreCase(dietType)) {
            return "Adopting 2-3 plant-based days per week can reduce dietary carbon emissions by up to 35%.";
        }
        if (foodWastePercent > 15.0) {
            return "Plan weekly meals and compost scraps to cut avoidable food-waste emissions.";
        }
        if (localFoodPercent < 40.0) {
            return "Choose seasonal, locally grown produce to trim cold-chain and transport emissions.";
        }
        return "Your diet already has a relatively light footprint—keep minimizing food waste!";
    }
}
