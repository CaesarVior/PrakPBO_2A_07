package com.fintrack.ui.components;

import com.fintrack.model.Category;
import com.fintrack.ui.theme.AppTheme;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Custom Java2D Donut Chart for Expense Breakdown by Category.
 */
public class DonutChartPanel extends JPanel {
    private Map<Category, Double> data = new LinkedHashMap<>();

    public DonutChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(380, 220));
    }

    public void setData(Map<Category, Double> data) {
        this.data = new LinkedHashMap<>(data);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        double total = data.values().stream().mapToDouble(Double::doubleValue).sum();
        int w = getWidth();
        int h = getHeight();

        if (total <= 0) {
            g2.setColor(AppTheme.TEXT_SECONDARY);
            g2.setFont(AppTheme.FONT_BODY);
            String empty = "Belum ada pengeluaran bulan ini";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(empty, (w - fm.stringWidth(empty)) / 2, h / 2);
            g2.dispose();
            return;
        }

        int diameter = Math.min(w / 2, h - 20);
        diameter = Math.max(diameter, 120);
        int cx = 20;
        int cy = (h - diameter) / 2;

        List<Map.Entry<Category, Double>> entries = new ArrayList<>(data.entrySet());
        entries.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        double startAngle = 90.0;
        for (Map.Entry<Category, Double> entry : entries) {
            double sweep = -(entry.getValue() / total) * 360.0;
            g2.setColor(AppTheme.getCategoryColor(entry.getKey()));
            g2.fill(new Arc2D.Double(cx, cy, diameter, diameter, startAngle, sweep, Arc2D.PIE));
            startAngle += sweep;
        }

        // Inner donut hole
        int holeSize = (int) (diameter * 0.62);
        int hx = cx + (diameter - holeSize) / 2;
        int hy = cy + (diameter - holeSize) / 2;
        g2.setColor(AppTheme.BG_CARD);
        g2.fill(new Ellipse2D.Double(hx, hy, holeSize, holeSize));

        // Center total text
        g2.setColor(AppTheme.TEXT_SECONDARY);
        g2.setFont(AppTheme.FONT_SMALL);
        String lbl = "Total Keluar";
        FontMetrics fmSmall = g2.getFontMetrics();
        g2.drawString(lbl, hx + (holeSize - fmSmall.stringWidth(lbl)) / 2, hy + holeSize / 2 - 4);

        g2.setColor(AppTheme.TEXT_PRIMARY);
        g2.setFont(AppTheme.FONT_BODY_BOLD);
        String totalText = formatCompact(total);
        FontMetrics fmBold = g2.getFontMetrics();
        g2.drawString(totalText, hx + (holeSize - fmBold.stringWidth(totalText)) / 2, hy + holeSize / 2 + 14);

        // Legend on the right
        int legendX = cx + diameter + 24;
        int legendY = Math.max(20, cy + 8);
        int rowHeight = 26;
        int maxRows = Math.min(entries.size(), (h - 20) / rowHeight);

        for (int i = 0; i < maxRows; i++) {
            Map.Entry<Category, Double> entry = entries.get(i);
            int y = legendY + i * rowHeight;

            g2.setColor(AppTheme.getCategoryColor(entry.getKey()));
            g2.fillRoundRect(legendX, y, 10, 10, 4, 4);

            g2.setColor(AppTheme.TEXT_PRIMARY);
            g2.setFont(AppTheme.FONT_SMALL);
            double pct = (entry.getValue() / total) * 100.0;
            String text = String.format("%s (%.0f%%)", entry.getKey().getDisplayName(), pct);
            g2.drawString(text, legendX + 18, y + 9);
        }

        g2.setStroke(new BasicStroke(1f));
        g2.dispose();
    }

    private String formatCompact(double value) {
        if (value >= 1_000_000) {
            return String.format("Rp %.1fjt", value / 1_000_000.0);
        } else if (value >= 1_000) {
            return String.format("Rp %.0frb", value / 1_000.0);
        }
        return AppTheme.formatIdr(value);
    }
}
