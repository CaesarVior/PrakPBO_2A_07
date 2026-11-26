package com.fintrack.ui.components;

import com.fintrack.ui.theme.AppTheme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Custom Java2D Grouped Bar Chart comparing monthly Income vs Expense.
 */
public class BarChartPanel extends JPanel {
    private Map<YearMonth, double[]> monthlyData = new LinkedHashMap<>();

    public BarChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(420, 220));
    }

    public void setData(Map<YearMonth, double[]> monthlyData) {
        this.monthlyData = new LinkedHashMap<>(monthlyData);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int padLeft = 56;
        int padRight = 20;
        int padTop = 32;
        int padBottom = 34;

        int chartW = w - padLeft - padRight;
        int chartH = h - padTop - padBottom;

        if (monthlyData.isEmpty() || chartW <= 0 || chartH <= 0) {
            g2.dispose();
            return;
        }

        double maxVal = 1_000_000;
        for (double[] pair : monthlyData.values()) {
            maxVal = Math.max(maxVal, Math.max(pair[0], pair[1]));
        }
        maxVal *= 1.15; // Headroom

        // Legend top-right
        g2.setFont(AppTheme.FONT_SMALL);
        g2.setColor(AppTheme.SUCCESS);
        g2.fillRoundRect(w - 175, 6, 10, 10, 3, 3);
        g2.setColor(AppTheme.TEXT_SECONDARY);
        g2.drawString("Pemasukan", w - 160, 15);

        g2.setColor(AppTheme.DANGER);
        g2.fillRoundRect(w - 90, 6, 10, 10, 3, 3);
        g2.setColor(AppTheme.TEXT_SECONDARY);
        g2.drawString("Keluar", w - 75, 15);

        // Grid lines
        int gridLines = 4;
        for (int i = 0; i <= gridLines; i++) {
            int y = padTop + (int) ((chartH / (double) gridLines) * i);
            g2.setColor(new Color(241, 245, 249));
            g2.drawLine(padLeft, y, w - padRight, y);

            double val = maxVal * (1.0 - (i / (double) gridLines));
            g2.setColor(AppTheme.TEXT_SECONDARY);
            String label = String.format("%.1fjt", val / 1_000_000.0);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, padLeft - fm.stringWidth(label) - 8, y + 4);
        }

        // Bars
        int count = monthlyData.size();
        int groupWidth = chartW / count;
        int barWidth = Math.min(24, Math.max(12, groupWidth / 4));
        int gap = 6;

        int idx = 0;
        Locale idLocale = Locale.of("id", "ID");
        for (Map.Entry<YearMonth, double[]> entry : monthlyData.entrySet()) {
            int groupCenter = padLeft + idx * groupWidth + groupWidth / 2;
            double income = entry.getValue()[0];
            double expense = entry.getValue()[1];

            int incH = (int) ((income / maxVal) * chartH);
            int expH = (int) ((expense / maxVal) * chartH);

            // Income bar
            g2.setColor(AppTheme.SUCCESS);
            g2.fill(new RoundRectangle2D.Double(
                    groupCenter - barWidth - gap / 2.0,
                    padTop + chartH - incH,
                    barWidth, Math.max(2, incH), 6, 6));

            // Expense bar
            g2.setColor(AppTheme.DANGER);
            g2.fill(new RoundRectangle2D.Double(
                    groupCenter + gap / 2.0,
                    padTop + chartH - expH,
                    barWidth, Math.max(2, expH), 6, 6));

            // Month label
            String monthName = entry.getKey().getMonth().getDisplayName(TextStyle.SHORT, idLocale);
            g2.setColor(AppTheme.TEXT_SECONDARY);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(monthName, groupCenter - fm.stringWidth(monthName) / 2, h - 10);

            idx++;
        }

        g2.dispose();
    }
}
