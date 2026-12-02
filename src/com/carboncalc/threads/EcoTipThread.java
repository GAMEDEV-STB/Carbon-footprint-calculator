package com.carboncalc.threads;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/**
 * Background daemon thread extending {@link Thread} that periodically rotates
 * sustainability tips in the GUI status banner.
 */
public final class EcoTipThread extends Thread {

    private static final String[] ECO_TIPS = {
        "Tip: Switching 5 incandescent bulbs to LEDs saves ~180 kg CO2e per year.",
        "Tip: Taking public transit twice a week can cut commute emissions by ~40%.",
        "Tip: A single mature tree absorbs roughly 21.8 kg of CO2 per year.",
        "Tip: Reducing household food waste by half saves over 150 kg CO2e annually.",
        "Tip: Unplugging standby chargers and electronics trims 5-10% off home power bills.",
        "Tip: Choosing seasonal, locally sourced groceries cuts cold-chain transport emissions."
    };

    private final JLabel targetLabel;
    private volatile boolean running;
    private int currentIndex;

    public EcoTipThread(JLabel targetLabel) {
        super("Eco-Tip-Ticker-Thread");
        this.targetLabel = targetLabel;
        this.running = true;
        this.currentIndex = 0;
        setDaemon(true);
    }

    public void stopTicker() {
        running = false;
        interrupt();
    }

    @Override
    public void run() {
        while (running && !isInterrupted()) {
            final String tip = ECO_TIPS[currentIndex % ECO_TIPS.length];
            currentIndex++;

            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    if (targetLabel != null) {
                        targetLabel.setText(tip);
                    }
                }
            });

            try {
                Thread.sleep(6000);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
