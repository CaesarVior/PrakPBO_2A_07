package com.fintrack.ui.panels;

import com.fintrack.ui.theme.AppTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.plaf.DimensionUIResource;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

public class SidebarPanel extends JPanel {
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();
    private String activeKey = "dashboard";

    public SidebarPanel(Consumer<String> onNavigate) {
        setBackground(AppTheme.BG_SIDEBAR);
        setPreferredSize(new DimensionUIResource(230, 0));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(24, 16, 20, 16));

        // Brand Header
        JPanel brandPanel = new JPanel();
        brandPanel.setOpaque(false);
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel title = new JLabel("FinTrack Studio");
        title.setFont(AppTheme.FONT_BRAND);
        title.setForeground(AppTheme.TEXT_ON_DARK);

        JLabel subtitle = new JLabel("Personal Finance & SOLID");
        subtitle.setFont(AppTheme.FONT_SMALL);
        subtitle.setForeground(AppTheme.TEXT_MUTED_DARK);

        brandPanel.add(title);
        brandPanel.add(Box.createVerticalStrut(4));
        brandPanel.add(subtitle);
        brandPanel.add(Box.createVerticalStrut(28));

        // Navigation Items
        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setAlignmentX(LEFT_ALIGNMENT);

        addNavItem(navList, "dashboard", "Dashboard", onNavigate);
        addNavItem(navList, "transactions", "Transaksi", onNavigate);
        addNavItem(navList, "budgets", "Anggaran & Target", onNavigate);

        // Footer badge
        JLabel footer = new JLabel("Mode: In-Memory Dummy Data");
        footer.setFont(AppTheme.FONT_SMALL);
        footer.setForeground(AppTheme.TEXT_MUTED_DARK);
        footer.setAlignmentX(LEFT_ALIGNMENT);

        add(brandPanel);
        add(navList);
        add(Box.createVerticalGlue());
        add(footer);

        setActive("dashboard");
    }

    private void addNavItem(JPanel container, String key, String label, Consumer<String> onNavigate) {
        NavButton btn = new NavButton(label);
        btn.addActionListener(e -> {
            setActive(key);
            onNavigate.accept(key);
        });
        navButtons.put(key, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(6));
    }

    public void setActive(String key) {
        this.activeKey = key;
        navButtons.forEach((k, btn) -> btn.setActive(k.equals(activeKey)));
    }

    private static class NavButton extends JButton {
        private boolean active;
        private boolean hovered;

        NavButton(String text) {
            super(text);
            setFont(AppTheme.FONT_BODY_BOLD);
            setForeground(AppTheme.TEXT_MUTED_DARK);
            setHorizontalAlignment(SwingConstants.LEFT);
            setMaximumSize(new DimensionUIResource(Integer.MAX_VALUE, 42));
            setPreferredSize(new DimensionUIResource(190, 42));
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? AppTheme.TEXT_ON_DARK : AppTheme.TEXT_MUTED_DARK);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(AppTheme.PRIMARY);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
            } else if (hovered) {
                g2.setColor(AppTheme.BG_SIDEBAR_HOVER);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
