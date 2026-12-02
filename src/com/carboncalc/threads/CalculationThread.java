package com.carboncalc.threads;

import com.carboncalc.exceptions.CalculationException;
import com.carboncalc.exceptions.InvalidInputException;
import com.carboncalc.interfaces.CalculationListener;
import com.carboncalc.model.CarbonFootprintResult;
import com.carboncalc.model.CarbonFootprintResult.CategoryBreakdown;
import com.carboncalc.model.EmissionSource;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

/**
 * Worker thread extending {@link Thread} to validate and compute carbon footprint
 * across all emission sources asynchronously without blocking the Swing Event Dispatch Thread.
 */
public final class CalculationThread extends Thread {

    private final List<EmissionSource> sources;
    private final CalculationListener listener;

    public CalculationThread(List<EmissionSource> sources, CalculationListener listener) {
        super("Carbon-Calculation-Worker");
        this.sources = new ArrayList<EmissionSource>(sources);
        this.listener = listener;
        setDaemon(true);
    }

    @Override
    public void run() {
        try {
            if (sources.isEmpty()) {
                throw new InvalidInputException("Sources", "No emission sources provided.");
            }

            int count = sources.size();
            double[] monthlyValues = new double[count];
            double[] annualValues = new double[count];
            double totalMonthly = 0.0;
            double totalAnnual = 0.0;

            for (int i = 0; i < count; i++) {
                if (isInterrupted()) {
                    return;
                }
                EmissionSource source = sources.get(i);
                int progress = (int) (((i + 0.5) / count) * 80.0);
                notifyProgress(progress, "Validating & calculating " + source.getCategoryName() + "...");

                source.validate();
                monthlyValues[i] = source.calculateMonthlyEmission();
                annualValues[i] = source.calculateAnnualEmission();
                totalMonthly += monthlyValues[i];
                totalAnnual += annualValues[i];

                // Short pause to visualize multi-step thread execution in the GUI progress bar
                Thread.sleep(110);
            }

            notifyProgress(90, "Aggregating footprint totals & recommendations...");
            List<CategoryBreakdown> breakdowns = new ArrayList<CategoryBreakdown>();
            for (int i = 0; i < count; i++) {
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

            Thread.sleep(90);
            final CarbonFootprintResult result = new CarbonFootprintResult(breakdowns, totalMonthly, totalAnnual);
            notifyProgress(100, "Calculation complete.");
            notifyComplete(result);

        } catch (InvalidInputException ex) {
            notifyError(ex.getMessage());
        } catch (CalculationException ex) {
            notifyError("Calculation error: " + ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            notifyError("Calculation was interrupted.");
        } catch (Exception ex) {
            notifyError("Unexpected error: " + ex.getMessage());
        }
    }

    private void notifyProgress(final int percent, final String message) {
        if (listener == null) {
            return;
        }
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                listener.onProgressUpdate(percent, message);
            }
        });
    }

    private void notifyComplete(final CarbonFootprintResult result) {
        if (listener == null) {
            return;
        }
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                listener.onCalculationComplete(result);
            }
        });
    }

    private void notifyError(final String errorMessage) {
        if (listener == null) {
            return;
        }
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                listener.onCalculationError(errorMessage);
            }
        });
    }
}
