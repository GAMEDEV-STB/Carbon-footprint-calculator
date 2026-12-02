package com.carboncalc.app;

import com.carboncalc.ui.CarbonCalculatorFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the Pure Java Carbon Footprint Calculator application.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Java Swing Look & Feel if system L&F is unavailable
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                CarbonCalculatorFrame frame = new CarbonCalculatorFrame();
                frame.setVisible(true);
            }
        });
    }
}
