package com.carboncalc.interfaces;

/**
 * Interface for generating structured recommendations and printable report summaries.
 */
public interface Reportable {

    /**
     * Returns an actionable sustainability recommendation tailored to this source.
     *
     * @return recommendation text
     */
    String getRecommendation();

    /**
     * Returns a formatted summary line suitable for reports and exports.
     *
     * @return formatted summary string
     */
    String toReportSummary();
}
