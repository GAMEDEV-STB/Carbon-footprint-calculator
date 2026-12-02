package com.carboncalc.service;

import com.carboncalc.exceptions.CalculationException;
import com.carboncalc.exceptions.InvalidInputException;
import com.carboncalc.model.CarbonFootprintResult;
import com.carboncalc.model.CarbonFootprintResult.CategoryBreakdown;
import com.carboncalc.model.EmissionSource;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * Service class containing static parsing utilities, overloaded calculation methods,
 * and report generation logic.
 */
public class FootprintCalculatorService {

    private final String calculatorVersion;

    public FootprintCalculatorService() {
        this("1.0");
    }

    public FootprintCalculatorService(String calculatorVersion) {
        this.calculatorVersion = calculatorVersion;
    }

    public String getCalculatorVersion() {
        return calculatorVersion;
    }

    /**
     * Parses a text field into a non-negative double, throwing {@link InvalidInputException}.
     */
    public static double parseDoubleField(String fieldName, String rawText) throws InvalidInputException {
        if (rawText == null || rawText.trim().isEmpty()) {
            throw new InvalidInputException(fieldName, "Field cannot be empty.");
        }
        try {
            double value = Double.parseDouble(rawText.trim());
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new InvalidInputException(fieldName, "Must be a finite number.");
            }
            if (value < 0) {
                throw new InvalidInputException(fieldName, "Value cannot be negative.");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new InvalidInputException(fieldName, "Please enter a valid number (e.g., 120 or 45.5).", ex);
        }
    }

    /**
     * Parses a text field into a non-negative integer, throwing {@link InvalidInputException}.
     */
    public static int parseIntField(String fieldName, String rawText) throws InvalidInputException {
        if (rawText == null || rawText.trim().isEmpty()) {
            throw new InvalidInputException(fieldName, "Field cannot be empty.");
        }
        try {
            int value = Integer.parseInt(rawText.trim());
            if (value < 0) {
                throw new InvalidInputException(fieldName, "Value cannot be negative.");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new InvalidInputException(fieldName, "Please enter a valid whole number (e.g., 2).", ex);
        }
    }

    /**
     * Overloaded method: calculates footprint from varargs of {@link EmissionSource}.
     */
    public CarbonFootprintResult calculate(EmissionSource... sources)
            throws InvalidInputException, CalculationException {
        if (sources == null || sources.length == 0) {
            throw new InvalidInputException("Emission Sources", "At least one emission source is required.");
        }
        return calculate(Arrays.asList(sources));
    }

    /**
     * Overloaded method: calculates footprint from a list of {@link EmissionSource}.
     */
    public CarbonFootprintResult calculate(List<EmissionSource> sources)
            throws InvalidInputException, CalculationException {
        if (sources == null || sources.isEmpty()) {
            throw new InvalidInputException("Emission Sources", "Emission source list cannot be empty.");
        }

        double[] monthlyValues = new double[sources.size()];
        double[] annualValues = new double[sources.size()];
        double totalMonthly = 0.0;
        double totalAnnual = 0.0;

        for (int i = 0; i < sources.size(); i++) {
            EmissionSource source = sources.get(i);
            if (source == null) {
                throw new CalculationException("Encountered a null emission source at index " + i);
            }
            source.validate();
            monthlyValues[i] = source.calculateMonthlyEmission();
            annualValues[i] = source.calculateAnnualEmission();
            totalMonthly += monthlyValues[i];
            totalAnnual += annualValues[i];
        }

        List<CategoryBreakdown> breakdowns = new ArrayList<CategoryBreakdown>();
        for (int i = 0; i < sources.size(); i++) {
            EmissionSource source = sources.get(i);
            double share = (totalMonthly > 0.0) ? (monthlyValues[i] / totalMonthly) * 100.0 : 0.0;
            breakdowns.add(new CategoryBreakdown(
                    source.getCategoryName(),
                    monthlyValues[i],
                    annualValues[i],
                    share,
                    source.getRecommendation()
            ));
        }

        return new CarbonFootprintResult(breakdowns, totalMonthly, totalAnnual);
    }

    /**
     * Formats a complete, human-readable carbon footprint report.
     */
    public String formatTextReport(CarbonFootprintResult result) {
        StringBuilder sb = new StringBuilder();
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        sb.append("====================================================================\n");
        sb.append("                 CARBON FOOTPRINT ASSESSMENT REPORT                 \n");
        sb.append("====================================================================\n");
        sb.append("Generated On        : ").append(timestamp).append("\n");
        sb.append("Calculator Version  : v").append(calculatorVersion).append("\n");
        sb.append(String.format("Total Monthly CO2e  : %.2f kg CO2e%n", result.getTotalMonthlyKg()));
        sb.append(String.format("Total Annual CO2e   : %.2f kg CO2e (%.2f tonnes)%n",
                result.getTotalAnnualKg(), result.getTotalAnnualTonnes()));
        sb.append("Impact Rating       : ").append(result.getImpactRating()).append("\n");
        sb.append("Trees to Offset/Yr  : ").append(result.getTreesNeededToOffset()).append(" mature trees\n");
        sb.append(String.format("Paris 2030 Target   : %.1f tonnes/year | Global Avg: %.1f tonnes/year%n",
                CarbonFootprintResult.PARIS_TARGET_ANNUAL_TONNES,
                CarbonFootprintResult.GLOBAL_AVERAGE_ANNUAL_TONNES));
        sb.append("--------------------------------------------------------------------\n");
        sb.append("CATEGORY BREAKDOWN\n");
        sb.append("--------------------------------------------------------------------\n");

        List<CategoryBreakdown> list = result.getBreakdowns();
        for (int i = 0; i < list.size(); i++) {
            CategoryBreakdown item = list.get(i);
            sb.append(String.format("%-18s | %8.2f kg/mo | %9.2f kg/yr | %5.1f%%%n",
                    item.getCategoryName(), item.getMonthlyKg(), item.getAnnualKg(), item.getPercentageShare()));
            sb.append("   -> Recommendation: ").append(item.getRecommendation()).append("\n");
        }
        sb.append("====================================================================\n");
        return sb.toString();
    }
}
