package com.fintrack.ui.components;

import com.fintrack.ui.theme.AppTheme;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Custom rounded card container with anti-aliased border.
 */
public class RoundedPanel extends JPanel {
    private final int arc;
    private Color borderColor = AppTheme.BORDER_SUBTLE;

    public RoundedPanel() {
        this(16);
    }

    public RoundedPanel(int arc) {
        this.arc = arc;
        setOpaque(false);
        setBackground(AppTheme.BG_CARD);
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D rect = new RoundRectangle2D.Double(0.5, 0.5, w - 1.5, h - 1.5, arc, arc);

        g2.setColor(getBackground());
        g2.fill(rect);

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(rect);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
