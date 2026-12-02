package com.carboncalc;

import com.carboncalc.exceptions.CalculationException;
import com.carboncalc.exceptions.InvalidInputException;
import com.carboncalc.interfaces.CalculationListener;
import com.carboncalc.interfaces.CarbonCalculable;
import com.carboncalc.interfaces.Reportable;
import com.carboncalc.interfaces.Validatable;
import com.carboncalc.model.CarbonFootprintResult;
import com.carboncalc.model.DietEmission;
import com.carboncalc.model.EmissionSource;
import com.carboncalc.model.HomeEnergyEmission;
import com.carboncalc.model.LifestyleEmission;
import com.carboncalc.model.TransportEmission;
import com.carboncalc.service.FootprintCalculatorService;
import com.carboncalc.threads.CalculationThread;
import com.carboncalc.threads.ReportExportTask;
import com.carboncalc.ui.CarbonCalculatorFrame;
import com.carboncalc.ui.ChartPanel;

import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Pure Java verification suite testing OOP polymorphism, constructors,
 * exception handling, calculation math, threads, report export, and 2D chart rendering.
 */
public class VerificationTest {

    public static void main(String[] args) throws Exception {
        testInheritanceAndInterfaces();
        testValidationAndExceptions();
        testCalculationServiceAndMath();
        testCalculationThread();
        testReportExportRunnable();
        testChartPanelRendering();
        testGuiFrameConstruction();
        System.out.println("ALL VERIFICATION TESTS PASSED SUCCESSFULLY.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Test failed: " + message);
        }
    }

    private static void testInheritanceAndInterfaces() {
        EmissionSource t = new TransportEmission();
        EmissionSource h = new HomeEnergyEmission();
        EmissionSource d = new DietEmission();
        EmissionSource l = new LifestyleEmission();

        EmissionSource[] all = {t, h, d, l};
        for (int i = 0; i < all.length; i++) {
            check(all[i] instanceof CarbonCalculable, "Must implement CarbonCalculable");
            check(all[i] instanceof Validatable, "Must implement Validatable");
            check(all[i] instanceof Reportable, "Must implement Reportable");
            check(all[i].getCategoryName() != null && !all[i].getCategoryName().isEmpty(),
                    "Category name must be set");
        }
        System.out.println("[PASS] Inheritance, abstract class, constructors & interfaces");
    }

    private static void testValidationAndExceptions() {
        boolean caughtNegative = false;
        try {
            new TransportEmission(-10, TransportEmission.FUEL_PETROL, 0, 0, 0).validate();
        } catch (InvalidInputException ex) {
            caughtNegative = true;
        }
        check(caughtNegative, "Negative car km should throw InvalidInputException");

        boolean caughtPercentage = false;
        try {
            new HomeEnergyEmission(100, 1, 0, 120.0, 2).validate();
        } catch (InvalidInputException ex) {
            caughtPercentage = true;
        }
        check(caughtPercentage, "Renewable > 100% should throw InvalidInputException");

        boolean caughtMembers = false;
        try {
            new HomeEnergyEmission(100, 1, 0, 10.0, 0).validate();
        } catch (InvalidInputException ex) {
            caughtMembers = true;
        }
        check(caughtMembers, "Household members = 0 should throw InvalidInputException");

        boolean caughtParse = false;
        try {
            FootprintCalculatorService.parseDoubleField("Test", "abc");
        } catch (InvalidInputException ex) {
            caughtParse = true;
        }
        check(caughtParse, "Non-numeric string should throw InvalidInputException");

        boolean caughtCalcEx = false;
        try {
            new DietEmission("UnknownDiet", 10, 5).calculateMonthlyEmission();
        } catch (CalculationException ex) {
            caughtCalcEx = true;
        }
        check(caughtCalcEx, "Unknown diet should throw CalculationException");

        System.out.println("[PASS] Custom exception handling & input validation");
    }

    private static void testCalculationServiceAndMath() throws Exception {
        TransportEmission transport = new TransportEmission(450, TransportEmission.FUEL_PETROL, 120, 2, 0);
        HomeEnergyEmission home = new HomeEnergyEmission(260, 1, 15, 15, 3);
        DietEmission diet = new DietEmission(DietEmission.DIET_BALANCED, 35, 10);
        LifestyleEmission lifestyle = new LifestyleEmission(180, 4.5, 45);

        FootprintCalculatorService service = new FootprintCalculatorService("1.0");
        CarbonFootprintResult result = service.calculate(transport, home, diet, lifestyle);

        check(result.getBreakdowns().size() == 4, "Should contain 4 category breakdowns");
        check(result.getTotalMonthlyKg() > 0, "Total monthly CO2e must be positive");
        check(Math.abs(result.getTotalAnnualKg() - result.getTotalMonthlyKg() * 12.0) < 0.01,
                "Annual CO2e must equal 12 * monthly");
        check(result.getTreesNeededToOffset() > 0, "Trees needed must be positive");

        String report = service.formatTextReport(result);
        check(report.contains("CARBON FOOTPRINT ASSESSMENT REPORT"), "Report header missing");
        check(report.contains("Transportation"), "Report missing Transportation breakdown");
        System.out.println("[PASS] Overloaded calculation service & math accuracy");
    }

    private static void testCalculationThread() throws Exception {
        List<EmissionSource> sources = Arrays.<EmissionSource>asList(
                new TransportEmission(200, TransportEmission.FUEL_ELECTRIC, 50, 0, 0),
                new HomeEnergyEmission(180, 0, 10, 40, 2),
                new DietEmission(DietEmission.DIET_VEGETARIAN, 60, 5),
                new LifestyleEmission(100, 2.0, 70)
        );

        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicReference<CarbonFootprintResult> resultRef = new AtomicReference<CarbonFootprintResult>();
        final AtomicReference<String> errorRef = new AtomicReference<String>();

        CalculationThread thread = new CalculationThread(sources, new CalculationListener() {
            @Override
            public void onProgressUpdate(int percentComplete, String statusMessage) {
                // Progress callback received on EDT
            }

            @Override
            public void onCalculationComplete(CarbonFootprintResult result) {
                resultRef.set(result);
                latch.countDown();
            }

            @Override
            public void onCalculationError(String errorMessage) {
                errorRef.set(errorMessage);
                latch.countDown();
            }
        });
        thread.start();

        boolean completed = latch.await(10, TimeUnit.SECONDS);
        check(completed, "CalculationThread timed out");
        check(errorRef.get() == null, "Unexpected CalculationThread error: " + errorRef.get());
        check(resultRef.get() != null && resultRef.get().getTotalAnnualTonnes() > 0,
                "CalculationThread should produce valid CarbonFootprintResult");
        System.out.println("[PASS] CalculationThread async execution & listener callback");
    }

    private static void testReportExportRunnable() throws Exception {
        FootprintCalculatorService service = new FootprintCalculatorService();
        CarbonFootprintResult result = service.calculate(
                new TransportEmission(100, TransportEmission.FUEL_HYBRID, 0, 0, 0),
                new DietEmission()
        );

        File tempFile = File.createTempFile("carbon_report_test_", ".txt");
        tempFile.deleteOnExit();

        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicBoolean success = new AtomicBoolean(false);

        ReportExportTask task = new ReportExportTask(tempFile, result, service, new ReportExportTask.ExportCallback() {
            @Override
            public void onExportSuccess(File file) {
                success.set(true);
                latch.countDown();
            }

            @Override
            public void onExportFailure(String errorMessage) {
                latch.countDown();
            }
        });

        Thread exportThread = new Thread(task, "Test-Export-Thread");
        exportThread.start();

        boolean completed = latch.await(5, TimeUnit.SECONDS);
        check(completed && success.get(), "ReportExportTask failed to complete");
        String content = new String(Files.readAllBytes(tempFile.toPath()));
        check(content.contains("CARBON FOOTPRINT ASSESSMENT REPORT"), "Exported file content invalid");
        System.out.println("[PASS] ReportExportTask Runnable background file export");
    }

    private static void testChartPanelRendering() throws Exception {
        FootprintCalculatorService service = new FootprintCalculatorService();
        CarbonFootprintResult result = service.calculate(
                new TransportEmission(300, TransportEmission.FUEL_PETROL, 100, 1, 0),
                new HomeEnergyEmission(200, 1, 10, 20, 2),
                new DietEmission(),
                new LifestyleEmission()
        );

        ChartPanel panel = new ChartPanel();
        panel.setSize(600, 260);
        panel.setResult(result);

        BufferedImage img = new BufferedImage(600, 260, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        panel.printAll(g2);
        g2.dispose();
        System.out.println("[PASS] ChartPanel Java 2D rendering");
    }

    private static void testGuiFrameConstruction() throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("[SKIP] Headless environment - skipping JFrame creation");
            return;
        }
        final AtomicReference<Throwable> err = new AtomicReference<Throwable>();
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                try {
                    CarbonCalculatorFrame frame = new CarbonCalculatorFrame();
                    frame.doLayout();
                    frame.dispose();
                } catch (Throwable t) {
                    err.set(t);
                }
            }
        });
        check(err.get() == null, "GUI frame construction failed: " + err.get());
        System.out.println("[PASS] CarbonCalculatorFrame Swing GUI construction");
    }
}
