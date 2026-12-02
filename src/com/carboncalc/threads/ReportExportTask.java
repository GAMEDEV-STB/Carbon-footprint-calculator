package com.carboncalc.threads;

import com.carboncalc.model.CarbonFootprintResult;
import com.carboncalc.service.FootprintCalculatorService;

import javax.swing.SwingUtilities;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Background task implementing {@link Runnable} to export a carbon footprint report
 * to disk without blocking the GUI thread.
 */
public class ReportExportTask implements Runnable {

    /**
     * Callback interface for export completion notifications.
     */
    public interface ExportCallback {
        void onExportSuccess(File file);
        void onExportFailure(String errorMessage);
    }

    private final File destinationFile;
    private final CarbonFootprintResult result;
    private final FootprintCalculatorService service;
    private final ExportCallback callback;

    public ReportExportTask(File destinationFile, CarbonFootprintResult result,
                            FootprintCalculatorService service, ExportCallback callback) {
        this.destinationFile = destinationFile;
        this.result = result;
        this.service = service;
        this.callback = callback;
    }

    @Override
    public void run() {
        BufferedWriter writer = null;
        try {
            String reportContent = service.formatTextReport(result);
            writer = new BufferedWriter(new FileWriter(destinationFile));
            writer.write(reportContent);
            writer.flush();

            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    if (callback != null) {
                        callback.onExportSuccess(destinationFile);
                    }
                }
            });
        } catch (final IOException ex) {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    if (callback != null) {
                        callback.onExportFailure("Could not write report: " + ex.getMessage());
                    }
                }
            });
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException ignored) {
                    // Best-effort stream close
                }
            }
        }
    }
}
