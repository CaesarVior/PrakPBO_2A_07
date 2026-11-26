package com.fintrack.ui.components;

import com.fintrack.ui.theme.AppTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.DimensionUIResource;

public class KpiCard extends RoundedPanel {
    private final JLabel valueLabel;
    private final JLabel subtitleLabel;

    public KpiCard(String title, ColorUIResource accentColor) {
        super(16);
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accentColor);
        accentBar.setPreferredSize(new DimensionUIResource(4, 56));
        accentBar.setMaximumSize(new DimensionUIResource(4, 72));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(AppTheme.FONT_SMALL);
        titleLabel.setForeground(AppTheme.TEXT_SECONDARY);

        valueLabel = new JLabel("-");
        valueLabel.setFont(AppTheme.FONT_KPI);
        valueLabel.setForeground(AppTheme.TEXT_PRIMARY);

        subtitleLabel = new JLabel(" ");
        subtitleLabel.setFont(AppTheme.FONT_SMALL);
        subtitleLabel.setForeground(accentColor);

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(valueLabel);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(subtitleLabel);

        add(accentBar);
        add(Box.createHorizontalStrut(12));
        add(textPanel);
        add(Box.createHorizontalGlue());
    }

    public void updateData(String value, String subtitle) {
        valueLabel.setText(value);
        subtitleLabel.setText(subtitle);
    }
}
