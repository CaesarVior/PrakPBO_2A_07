package com.fintrack.ui.components;

import com.fintrack.model.Budget;
import com.fintrack.ui.theme.AppTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.DimensionUIResource;

public class BudgetProgressCard extends RoundedPanel {
    public BudgetProgressCard(Budget budget, double spent, Runnable onEditLimit) {
        super(14);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        double ratio = budget.getMonthlyLimit() > 0 ? spent / budget.getMonthlyLimit() : 0;
        ColorUIResource barColor = ratio >= 1.0 ? AppTheme.DANGER : (ratio >= 0.8 ? AppTheme.WARNING : AppTheme.SUCCESS);

        JPanel topRow = new JPanel();
        topRow.setLayout(new BoxLayout(topRow, BoxLayout.X_AXIS));
        topRow.setOpaque(false);
        topRow.setAlignmentX(LEFT_ALIGNMENT);

        JLabel title = new JLabel(budget.getCategory().getDisplayName());
        title.setFont(AppTheme.FONT_BODY_BOLD);
        title.setForeground(AppTheme.TEXT_PRIMARY);

        JLabel pctLabel = new JLabel(String.format("%.0f%%", ratio * 100.0));
        pctLabel.setFont(AppTheme.FONT_BODY_BOLD);
        pctLabel.setForeground(barColor);

        topRow.add(title);
        topRow.add(Box.createHorizontalGlue());
        topRow.add(pctLabel);

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue((int) Math.min(100, Math.round(ratio * 100.0)));
        progressBar.setForeground(barColor);
        progressBar.setBackground(new ColorUIResource(226, 232, 240));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new DimensionUIResource(100, 10));
        progressBar.setMaximumSize(new DimensionUIResource(Integer.MAX_VALUE, 10));
        progressBar.setAlignmentX(LEFT_ALIGNMENT);

        JPanel bottomRow = new JPanel();
        bottomRow.setLayout(new BoxLayout(bottomRow, BoxLayout.X_AXIS));
        bottomRow.setOpaque(false);
        bottomRow.setAlignmentX(LEFT_ALIGNMENT);

        JLabel detail = new JLabel(AppTheme.formatIdr(spent) + " / " + AppTheme.formatIdr(budget.getMonthlyLimit()));
        detail.setFont(AppTheme.FONT_SMALL);
        detail.setForeground(AppTheme.TEXT_SECONDARY);

        ModernButton editBtn = ModernButton.secondary("Ubah Batas");
        editBtn.setFont(AppTheme.FONT_SMALL);
        editBtn.setPreferredSize(new DimensionUIResource(96, 28));
        editBtn.setMaximumSize(new DimensionUIResource(96, 28));
        editBtn.addActionListener(e -> onEditLimit.run());

        bottomRow.add(detail);
        bottomRow.add(Box.createHorizontalGlue());
        bottomRow.add(editBtn);

        add(topRow);
        add(Box.createVerticalStrut(10));
        add(progressBar);
        add(Box.createVerticalStrut(10));
        add(bottomRow);
    }
}
