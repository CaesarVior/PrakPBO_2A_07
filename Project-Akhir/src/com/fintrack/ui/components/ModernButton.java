package com.fintrack.ui.components;

import com.fintrack.ui.theme.AppTheme;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class ModernButton extends JButton {
    private Color baseColor;
    private Color hoverColor;
    private Color currentColor;
    private final int arc;

    public ModernButton(String text, Color baseColor, Color hoverColor, Color textColor) {
        super(text);
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
        this.currentColor = baseColor;
        this.arc = 10;

        setForeground(textColor);
        setFont(AppTheme.FONT_BODY_BOLD);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                currentColor = ModernButton.this.hoverColor;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                currentColor = ModernButton.this.baseColor;
                repaint();
            }
        });
    }

    public static ModernButton primary(String text) {
        return new ModernButton(text, AppTheme.PRIMARY, AppTheme.PRIMARY_HOVER, Color.WHITE);
    }

    public static ModernButton secondary(String text) {
        return new ModernButton(text, new Color(241, 245, 249), new Color(226, 232, 240), AppTheme.TEXT_PRIMARY);
    }

    public static ModernButton danger(String text) {
        return new ModernButton(text, AppTheme.DANGER_SOFT, new Color(254, 202, 202), AppTheme.DANGER);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(currentColor);
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), arc, arc));
        g2.dispose();
        super.paintComponent(g);
    }
}
