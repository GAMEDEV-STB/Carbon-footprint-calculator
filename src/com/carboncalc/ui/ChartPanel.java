package com.carboncalc.ui;

import com.carboncalc.model.CarbonFootprintResult;
import com.carboncalc.model.CarbonFootprintResult.CategoryBreakdown;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * Custom Swing panel using Java 2D Graphics to draw a donut breakdown chart
 * and an annual comparison bar against Paris 2030 and global averages.
 */
public final class ChartPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color[] SLICE_COLORS = {
        new Color(46, 125, 92),   // Transportation - Emerald
        new Color(52, 152, 219),  // Home Energy - Sky Blue
        new Color(243, 156, 18),  // Diet & Food - Amber
        new Color(142, 68, 173)   // Lifestyle & Waste - Plum
    };

    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_DARK = new Color(33, 47, 61);
    private static final Color TEXT_MUTED = new Color(110, 125, 138);
    private static final Color TRACK_BG = new Color(232, 238, 241);

    private transient CarbonFootprintResult result;

    public ChartPanel() {
        setBackground(CARD_BG);
        setPreferredSize(new Dimension(520, 260));
    }

    public void setResult(CarbonFootprintResult result) {
        this.result = result;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            if (result == null || result.getBreakdowns().isEmpty()) {
                drawEmptyState(g2, width, height);
                return;
            }

            drawDonutChart(g2, width, height);
            drawBenchmarkBars(g2, width, height);
        } finally {
            g2.dispose();
        }
    }

    private void drawEmptyState(Graphics2D g2, int width, int height) {
        g2.setColor(new Color(245, 249, 247));
        g2.fillRoundRect(12, 12, width - 24, height - 24, 16, 16);

        g2.setColor(new Color(200, 220, 210));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(12, 12, width - 24, height - 24, 16, 16);

        g2.setColor(TEXT_DARK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        String title = "No Footprint Calculated Yet";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(title, (width - fm.stringWidth(title)) / 2, height / 2 - 10);

        g2.setColor(TEXT_MUTED);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        String hint = "Enter your monthly habits on the left and click 'Calculate Footprint'.";
        FontMetrics fmHint = g2.getFontMetrics();
        g2.drawString(hint, (width - fmHint.stringWidth(hint)) / 2, height / 2 + 14);
    }

    private void drawDonutChart(Graphics2D g2, int width, int height) {
        int chartSize = Math.min(180, height - 44);
        int x = 22;
        int y = (height - chartSize) / 2;

        List<CategoryBreakdown> items = result.getBreakdowns();
        double total = result.getTotalMonthlyKg();
        double startAngle = 90.0;

        if (total <= 0.0) {
            g2.setColor(TRACK_BG);
            g2.fillOval(x, y, chartSize, chartSize);
        } else {
            for (int i = 0; i < items.size(); i++) {
                CategoryBreakdown item = items.get(i);
                double extent = -(item.getMonthlyKg() / total) * 360.0;
                g2.setColor(SLICE_COLORS[i % SLICE_COLORS.length]);
                Arc2D.Double arc = new Arc2D.Double(x, y, chartSize, chartSize, startAngle, extent, Arc2D.PIE);
                g2.fill(arc);
                startAngle += extent;
            }
        }

        // Inner donut hole
        int holeSize = (int) (chartSize * 0.56);
        int holeX = x + (chartSize - holeSize) / 2;
        int holeY = y + (chartSize - holeSize) / 2;
        g2.setColor(CARD_BG);
        g2.fillOval(holeX, holeY, holeSize, holeSize);

        // Center label
        g2.setColor(TEXT_DARK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        String centerVal = String.format("%.0f kg", result.getTotalMonthlyKg());
        FontMetrics fmVal = g2.getFontMetrics();
        g2.drawString(centerVal, x + (chartSize - fmVal.stringWidth(centerVal)) / 2, y + chartSize / 2 + 2);

        g2.setColor(TEXT_MUTED);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        String centerSub = "per month";
        FontMetrics fmSub = g2.getFontMetrics();
        g2.drawString(centerSub, x + (chartSize - fmSub.stringWidth(centerSub)) / 2, y + chartSize / 2 + 17);

        // Legend next to donut
        int legendX = x + chartSize + 20;
        int legendY = y + 14;
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.setColor(TEXT_DARK);
        g2.drawString("Category Share", legendX, legendY - 8);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        for (int i = 0; i < items.size(); i++) {
            CategoryBreakdown item = items.get(i);
            int rowY = legendY + 14 + (i * 28);

            g2.setColor(SLICE_COLORS[i % SLICE_COLORS.length]);
            g2.fillRoundRect(legendX, rowY - 10, 12, 12, 4, 4);

            g2.setColor(TEXT_DARK);
            String label = String.format("%s (%.1f%%)", item.getCategoryName(), item.getPercentageShare());
            g2.drawString(label, legendX + 18, rowY);
        }
    }

    private void drawBenchmarkBars(Graphics2D g2, int width, int height) {
        int barSectionX = Math.max(395, width / 2 + 65);
        int barWidth = width - barSectionX - 24;
        if (barWidth < 110) {
            return;
        }

        int startY = 34;
        g2.setColor(TEXT_DARK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString("Annual Benchmark (tonnes CO2e/yr)", barSectionX, startY);

        double userTonnes = result.getTotalAnnualTonnes();
        double maxScale = Math.max(8.0, Math.max(userTonnes * 1.15, CarbonFootprintResult.GLOBAL_AVERAGE_ANNUAL_TONNES + 1.0));

        drawSingleBar(g2, barSectionX, startY + 22, barWidth, "Your Footprint", userTonnes, maxScale,
                userTonnes <= CarbonFootprintResult.PARIS_TARGET_ANNUAL_TONNES
                        ? new Color(46, 125, 92)
                        : (userTonnes <= CarbonFootprintResult.GLOBAL_AVERAGE_ANNUAL_TONNES
                            ? new Color(243, 156, 18)
                            : new Color(192, 57, 43)));

        drawSingleBar(g2, barSectionX, startY + 76, barWidth, "Global Average",
                CarbonFootprintResult.GLOBAL_AVERAGE_ANNUAL_TONNES, maxScale, new Color(93, 109, 126));

        drawSingleBar(g2, barSectionX, startY + 130, barWidth, "Paris 2030 Target",
                CarbonFootprintResult.PARIS_TARGET_ANNUAL_TONNES, maxScale, new Color(39, 174, 96));
    }

    private void drawSingleBar(Graphics2D g2, int x, int y, int maxWidth, String label,
                               double value, double maxScale, Color barColor) {
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(TEXT_DARK);
        String text = String.format("%s: %.2f t", label, value);
        g2.drawString(text, x, y);

        int trackY = y + 6;
        int trackHeight = 14;
        g2.setColor(TRACK_BG);
        g2.fill(new RoundRectangle2D.Double(x, trackY, maxWidth, trackHeight, 8, 8));

        double ratio = Math.min(1.0, Math.max(0.02, value / maxScale));
        int fillWidth = (int) (maxWidth * ratio);
        g2.setColor(barColor);
        g2.fill(new RoundRectangle2D.Double(x, trackY, fillWidth, trackHeight, 8, 8));
    }
}
