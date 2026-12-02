package com.carboncalc.interfaces;

import com.carboncalc.model.CarbonFootprintResult;

/**
 * Callback interface used by background calculation threads to notify the GUI
 * of progress, completion, or errors.
 */
public interface CalculationListener {

    /**
     * Called when calculation progress advances.
     *
     * @param percentComplete progress from 0 to 100
     * @param statusMessage   human-readable current step
     */
    void onProgressUpdate(int percentComplete, String statusMessage);

    /**
     * Called when calculation completes successfully.
     *
     * @param result aggregated carbon footprint result
     */
    void onCalculationComplete(CarbonFootprintResult result);

    /**
     * Called if an error occurs during background calculation.
     *
     * @param errorMessage error description
     */
    void onCalculationError(String errorMessage);
}
