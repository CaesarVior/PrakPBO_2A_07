package com.fintrack.ui.panels;

import com.fintrack.model.Budget;
import com.fintrack.model.Category;
import com.fintrack.model.SavingsGoal;
import com.fintrack.service.BudgetService;
import com.fintrack.service.GoalService;
import com.fintrack.ui.components.BudgetProgressCard;
import com.fintrack.ui.components.ModernButton;
import com.fintrack.ui.components.RoundedPanel;
import com.fintrack.ui.dialogs.GoalDepositDialog;
import com.fintrack.ui.theme.AppTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.DimensionUIResource;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public class BudgetsGoalsPanel extends ViewPanel {
    private final BudgetService budgetService;
    private final GoalService goalService;

    private final JPanel budgetsGrid = new JPanel();
    private final JPanel goalsGrid = new JPanel();

    public BudgetsGoalsPanel(BudgetService budgetService, GoalService goalService) {
        this.budgetService = budgetService;
        this.goalService = goalService;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));

        JLabel h1 = new JLabel("Anggaran Bulanan & Target Tabungan");
        h1.setFont(AppTheme.FONT_H1);
        h1.setForeground(AppTheme.TEXT_PRIMARY);
        h1.setAlignmentX(LEFT_ALIGNMENT);
        add(h1);
        add(Box.createVerticalStrut(16));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel budgetSectionLbl = new JLabel("Batas Anggaran Kategori (Bulan Ini)");
        budgetSectionLbl.setFont(AppTheme.FONT_H2);
        budgetSectionLbl.setForeground(AppTheme.TEXT_PRIMARY);
        budgetSectionLbl.setAlignmentX(LEFT_ALIGNMENT);

        budgetsGrid.setLayout(new BoxLayout(budgetsGrid, BoxLayout.Y_AXIS));
        budgetsGrid.setOpaque(false);
        budgetsGrid.setAlignmentX(LEFT_ALIGNMENT);

        JPanel goalHeader = new JPanel();
        goalHeader.setLayout(new BoxLayout(goalHeader, BoxLayout.X_AXIS));
        goalHeader.setOpaque(false);
        goalHeader.setMaximumSize(new DimensionUIResource(Integer.MAX_VALUE, 40));
        goalHeader.setAlignmentX(LEFT_ALIGNMENT);

        JLabel goalSectionLbl = new JLabel("Target Tabungan (Savings Goals)");
        goalSectionLbl.setFont(AppTheme.FONT_H2);
        goalSectionLbl.setForeground(AppTheme.TEXT_PRIMARY);

        ModernButton addGoalBtn = ModernButton.primary("+ Target Baru");
        addGoalBtn.setPreferredSize(new DimensionUIResource(130, 34));
        addGoalBtn.setMaximumSize(new DimensionUIResource(130, 34));
        addGoalBtn.addActionListener(e -> {
            JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(this);
            new GoalDepositDialog(owner).showDialog().ifPresent(goalService::saveGoal);
        });

        goalHeader.add(goalSectionLbl);
        goalHeader.add(Box.createHorizontalGlue());
        goalHeader.add(addGoalBtn);

        goalsGrid.setLayout(new BoxLayout(goalsGrid, BoxLayout.Y_AXIS));
        goalsGrid.setOpaque(false);
        goalsGrid.setAlignmentX(LEFT_ALIGNMENT);

        content.add(budgetSectionLbl);
        content.add(Box.createVerticalStrut(12));
        content.add(budgetsGrid);
        content.add(Box.createVerticalStrut(24));
        content.add(goalHeader);
        content.add(Box.createVerticalStrut(12));
        content.add(goalsGrid);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setAlignmentX(LEFT_ALIGNMENT);

        add(scroll);
        refreshData();
    }

    @Override
    public void refreshData() {
        budgetsGrid.removeAll();
        Map<Category, Double> spending = budgetService.getMonthlySpendingByCategory(YearMonth.now());
        List<Budget> budgets = budgetService.getAllBudgets();
        for (int i = 0; i < budgets.size(); i += 2) {
            JPanel row = new JPanel();
            row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
            row.setOpaque(false);
            row.setAlignmentX(LEFT_ALIGNMENT);

            Budget b1 = budgets.get(i);
            row.add(new BudgetProgressCard(b1, spending.getOrDefault(b1.getCategory(), 0.0), () -> promptEditBudget(b1)));
            row.add(Box.createHorizontalStrut(14));
            if (i + 1 < budgets.size()) {
                Budget b2 = budgets.get(i + 1);
                row.add(new BudgetProgressCard(b2, spending.getOrDefault(b2.getCategory(), 0.0), () -> promptEditBudget(b2)));
            } else {
                row.add(Box.createHorizontalGlue());
            }
            budgetsGrid.add(row);
            budgetsGrid.add(Box.createVerticalStrut(14));
        }

        goalsGrid.removeAll();
        List<SavingsGoal> goals = goalService.getAllGoals();
        for (int i = 0; i < goals.size(); i += 2) {
            JPanel row = new JPanel();
            row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
            row.setOpaque(false);
            row.setAlignmentX(LEFT_ALIGNMENT);

            row.add(createGoalCard(goals.get(i)));
            row.add(Box.createHorizontalStrut(14));
            if (i + 1 < goals.size()) {
                row.add(createGoalCard(goals.get(i + 1)));
            } else {
                row.add(Box.createHorizontalGlue());
            }
            goalsGrid.add(row);
            goalsGrid.add(Box.createVerticalStrut(14));
        }

        revalidate();
        repaint();
    }

    private void promptEditBudget(Budget budget) {
        String input = JOptionPane.showInputDialog(
                this,
                "Masukkan batas anggaran baru untuk " + budget.getCategory().getDisplayName() + " (Rp):",
                String.format("%.0f", budget.getMonthlyLimit()));
        if (input != null && !input.trim().isEmpty()) {
            try {
                double newLimit = Double.parseDouble(input.trim().replace(",", "").replace(".", ""));
                if (newLimit > 0) {
                    budgetService.updateLimit(budget.getCategory(), newLimit);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Nominal tidak valid.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private RoundedPanel createGoalCard(SavingsGoal goal) {
        RoundedPanel card = new RoundedPanel(14);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.X_AXIS));
        top.setOpaque(false);
        top.setAlignmentX(LEFT_ALIGNMENT);

        JLabel title = new JLabel(goal.getName());
        title.setFont(AppTheme.FONT_BODY_BOLD);
        title.setForeground(AppTheme.TEXT_PRIMARY);

        double pct = goal.getProgressPercentage();
        JLabel pctLbl = new JLabel(String.format("%.0f%%", pct));
        pctLbl.setFont(AppTheme.FONT_BODY_BOLD);
        pctLbl.setForeground(goal.isCompleted() ? AppTheme.SUCCESS : AppTheme.PRIMARY);

        top.add(title);
        top.add(Box.createHorizontalGlue());
        top.add(pctLbl);

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue((int) Math.min(100, Math.round(pct)));
        progressBar.setForeground(goal.isCompleted() ? AppTheme.SUCCESS : AppTheme.PRIMARY);
        progressBar.setBackground(new ColorUIResource(226, 232, 240));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new DimensionUIResource(100, 10));
        progressBar.setMaximumSize(new DimensionUIResource(Integer.MAX_VALUE, 10));
        progressBar.setAlignmentX(LEFT_ALIGNMENT);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.X_AXIS));
        bottom.setOpaque(false);
        bottom.setAlignmentX(LEFT_ALIGNMENT);

        JLabel detail = new JLabel(AppTheme.formatIdr(goal.getCurrentAmount()) + " / " + AppTheme.formatIdr(goal.getTargetAmount()));
        detail.setFont(AppTheme.FONT_SMALL);
        detail.setForeground(AppTheme.TEXT_SECONDARY);

        ModernButton depositBtn = ModernButton.secondary("+ Setor Dana");
        depositBtn.setFont(AppTheme.FONT_SMALL);
        depositBtn.setPreferredSize(new DimensionUIResource(105, 28));
        depositBtn.setMaximumSize(new DimensionUIResource(105, 28));
        depositBtn.addActionListener(e -> {
            String val = JOptionPane.showInputDialog(this, "Nominal setoran untuk " + goal.getName() + " (Rp):");
            if (val != null && !val.trim().isEmpty()) {
                try {
                    double amt = Double.parseDouble(val.trim().replace(",", "").replace(".", ""));
                    if (amt > 0) {
                        goalService.deposit(goal.getId(), amt);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Nominal tidak valid.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        bottom.add(detail);
        bottom.add(Box.createHorizontalGlue());
        bottom.add(depositBtn);

        card.add(top);
        card.add(Box.createVerticalStrut(10));
        card.add(progressBar);
        card.add(Box.createVerticalStrut(10));
        card.add(bottom);
        return card;
    }
}
