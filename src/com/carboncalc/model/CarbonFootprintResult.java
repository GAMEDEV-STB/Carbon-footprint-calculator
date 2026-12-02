package com.carboncalc.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable-style result container summarizing all calculated carbon emissions,
 * ratings, tree offsets, and recommendations.
 */
public class CarbonFootprintResult {

    public static final double GLOBAL_AVERAGE_ANNUAL_TONNES = 4.7;
    public static final double PARIS_TARGET_ANNUAL_TONNES = 2.0;
    private static final double KG_ABSORBED_PER_TREE_PER_YEAR = 21.77;

    private final List<CategoryBreakdown> breakdowns;
    private final double totalMonthlyKg;
    private final double totalAnnualKg;
    private final double totalAnnualTonnes;
    private final int treesNeededToOffset;
    private final String impactRating;

    public CarbonFootprintResult(List<CategoryBreakdown> breakdowns,
                                 double totalMonthlyKg,
                                 double totalAnnualKg) {
        this.breakdowns = Collections.unmodifiableList(new ArrayList<CategoryBreakdown>(breakdowns));
        this.totalMonthlyKg = totalMonthlyKg;
        this.totalAnnualKg = totalAnnualKg;
        this.totalAnnualTonnes = totalAnnualKg / 1000.0;
        this.treesNeededToOffset = (int) Math.ceil(totalAnnualKg / KG_ABSORBED_PER_TREE_PER_YEAR);
        this.impactRating = evaluateImpactRating(this.totalAnnualTonnes);
    }

    private String evaluateImpactRating(double annualTonnes) {
        if (annualTonnes <= PARIS_TARGET_ANNUAL_TONNES) {
            return "Low Impact (Climate-Friendly)";
        } else if (annualTonnes <= GLOBAL_AVERAGE_ANNUAL_TONNES) {
            return "Moderate Impact (Below Global Avg)";
        } else if (annualTonnes <= 8.0) {
            return "High Impact (Above Global Avg)";
        } else {
            return "Very High Impact (Action Needed)";
        }
    }

    public List<CategoryBreakdown> getBreakdowns() {
        return breakdowns;
    }

    public double getTotalMonthlyKg() {
        return totalMonthlyKg;
    }

    public double getTotalAnnualKg() {
        return totalAnnualKg;
    }

    public double getTotalAnnualTonnes() {
        return totalAnnualTonnes;
    }

    public int getTreesNeededToOffset() {
        return treesNeededToOffset;
    }

    public String getImpactRating() {
        return impactRating;
    }

    /**
     * Nested static value class representing one emission category's share.
     */
    public static class CategoryBreakdown {
        private final String categoryName;
        private final double monthlyKg;
        private final double annualKg;
        private final double percentageShare;
        private final String recommendation;

        public CategoryBreakdown(String categoryName, double monthlyKg, double annualKg,
                                 double percentageShare, String recommendation) {
            this.categoryName = categoryName;
            this.monthlyKg = monthlyKg;
            this.annualKg = annualKg;
            this.percentageShare = percentageShare;
            this.recommendation = recommendation;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public double getMonthlyKg() {
            return monthlyKg;
        }

        public double getAnnualKg() {
            return annualKg;
        }

        public double getPercentageShare() {
            return percentageShare;
        }

        public String getRecommendation() {
            return recommendation;
        }
    }
}
