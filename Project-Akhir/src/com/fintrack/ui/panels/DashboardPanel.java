package com.fintrack.ui.panels;

import com.fintrack.model.Insight;
import com.fintrack.model.Transaction;
import com.fintrack.model.TransactionType;
import com.fintrack.service.AnalyticsService;
import com.fintrack.service.TransactionService;
import com.fintrack.ui.components.BarChartPanel;
import com.fintrack.ui.components.DonutChartPanel;
import com.fintrack.ui.components.KpiCard;
import com.fintrack.ui.components.ModernButton;
import com.fintrack.ui.components.RoundedPanel;
import com.fintrack.ui.dialogs.TransactionDialog;
import com.fintrack.ui.theme.AppTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.DimensionUIResource;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class DashboardPanel extends ViewPanel {
    private final AnalyticsService analyticsService;
    private final TransactionService transactionService;

    private final KpiCard balanceCard = new KpiCard("Total Saldo Keseluruhan", AppTheme.PRIMARY);
    private final KpiCard incomeCard = new KpiCard("Pemasukan Bulan Ini", AppTheme.SUCCESS);
    private final KpiCard expenseCard = new KpiCard("Pengeluaran Bulan Ini", AppTheme.DANGER);
    private final KpiCard savingsCard = new KpiCard("Rasio Tabungan", AppTheme.WARNING);

    private final BarChartPanel barChartPanel = new BarChartPanel();
    private final DonutChartPanel donutChartPanel = new DonutChartPanel();
    private final JPanel insightsContainer = new JPanel();
    private final JPanel recentTxContainer = new JPanel();

    public DashboardPanel(AnalyticsService analyticsService, TransactionService transactionService) {
        this.analyticsService = analyticsService;
        this.transactionService = transactionService;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));

        JPanel header = createHeader();
        header.setAlignmentX(LEFT_ALIGNMENT);
        add(header);
        add(Box.createVerticalStrut(16));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        // Row 1: KPI Cards
        JPanel kpiGrid = new JPanel();
        kpiGrid.setLayout(new BoxLayout(kpiGrid, BoxLayout.X_AXIS));
        kpiGrid.setOpaque(false);
        kpiGrid.setMaximumSize(new DimensionUIResource(Integer.MAX_VALUE, 108));
        kpiGrid.setAlignmentX(LEFT_ALIGNMENT);
        kpiGrid.add(balanceCard);
        kpiGrid.add(Box.createHorizontalStrut(14));
        kpiGrid.add(incomeCard);
        kpiGrid.add(Box.createHorizontalStrut(14));
        kpiGrid.add(expenseCard);
        kpiGrid.add(Box.createHorizontalStrut(14));
        kpiGrid.add(savingsCard);

        // Row 2: Charts
        JPanel chartsGrid = new JPanel();
        chartsGrid.setLayout(new BoxLayout(chartsGrid, BoxLayout.X_AXIS));
        chartsGrid.setOpaque(false);
        chartsGrid.setMaximumSize(new DimensionUIResource(Integer.MAX_VALUE, 280));
        chartsGrid.setAlignmentX(LEFT_ALIGNMENT);
        chartsGrid.add(wrapCard("Arus Kas 4 Bulan Terakhir", barChartPanel));
        chartsGrid.add(Box.createHorizontalStrut(16));
        chartsGrid.add(wrapCard("Distribusi Pengeluaran Bulan Ini", donutChartPanel));

        // Row 3: Insights + Recent Transactions
        JPanel bottomGrid = new JPanel();
        bottomGrid.setLayout(new BoxLayout(bottomGrid, BoxLayout.X_AXIS));
        bottomGrid.setOpaque(false);
        bottomGrid.setAlignmentX(LEFT_ALIGNMENT);

        insightsContainer.setOpaque(false);
        insightsContainer.setLayout(new BoxLayout(insightsContainer, BoxLayout.Y_AXIS));

        recentTxContainer.setOpaque(false);
        recentTxContainer.setLayout(new BoxLayout(recentTxContainer, BoxLayout.Y_AXIS));

        bottomGrid.add(wrapCard("Insight Keuangan Otomatis", insightsContainer));
        bottomGrid.add(Box.createHorizontalStrut(16));
        bottomGrid.add(wrapCard("5 Transaksi Terbaru", recentTxContainer));

        content.add(kpiGrid);
        content.add(Box.createVerticalStrut(16));
        content.add(chartsGrid);
        content.add(Box.createVerticalStrut(16));
        content.add(bottomGrid);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setAlignmentX(LEFT_ALIGNMENT);

        add(scroll);
        refreshData();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.X_AXIS));
        header.setOpaque(false);
        header.setMaximumSize(new DimensionUIResource(Integer.MAX_VALUE, 54));

        YearMonth now = YearMonth.now();
        String monthLabel = now.getMonth().getDisplayName(TextStyle.FULL, Locale.of("id", "ID")) + " " + now.getYear();

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);
        JLabel h1 = new JLabel("Ringkasan Keuangan");
        h1.setFont(AppTheme.FONT_H1);
        h1.setForeground(AppTheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Periode aktif: " + monthLabel);
        sub.setFont(AppTheme.FONT_BODY);
        sub.setForeground(AppTheme.TEXT_SECONDARY);
        titles.add(h1);
        titles.add(Box.createVerticalStrut(2));
        titles.add(sub);

        ModernButton quickAddBtn = ModernButton.primary("+ Transaksi Cepat");
        quickAddBtn.setPreferredSize(new DimensionUIResource(160, 38));
        quickAddBtn.setMaximumSize(new DimensionUIResource(160, 38));
        quickAddBtn.addActionListener(e -> {
            JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(this);
            new TransactionDialog(owner, null).showDialog().ifPresent(transactionService::save);
        });

        header.add(titles);
        header.add(Box.createHorizontalGlue());
        header.add(quickAddBtn);
        return header;
    }

    private RoundedPanel wrapCard(String title, JPanel inner) {
        RoundedPanel card = new RoundedPanel(16);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(AppTheme.FONT_H2);
        titleLbl.setForeground(AppTheme.TEXT_PRIMARY);
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);

        inner.setAlignmentX(LEFT_ALIGNMENT);

        card.add(titleLbl);
        card.add(Box.createVerticalStrut(12));
        card.add(inner);
        return card;
    }

    @Override
    public void refreshData() {
        YearMonth currentMonth = YearMonth.now();
        double totalBalance = analyticsService.getTotalBalance();
        double monthIncome = analyticsService.getMonthlyIncome(currentMonth);
        double monthExpense = analyticsService.getMonthlyExpense(currentMonth);
        double savingsRate = analyticsService.getSavingsRate(currentMonth);

        balanceCard.updateData(AppTheme.formatIdr(totalBalance), "Akumulasi bersih");
        incomeCard.updateData(AppTheme.formatIdr(monthIncome), "Masuk bulan ini");
        expenseCard.updateData(AppTheme.formatIdr(monthExpense), "Keluar bulan ini");
        savingsCard.updateData(String.format("%.1f%%", savingsRate),
                savingsRate >= 20 ? "Target ideal tercapai" : "Target ideal >= 20%");

        barChartPanel.setData(analyticsService.getMonthlyCashflowHistory(4));
        donutChartPanel.setData(analyticsService.getExpenseBreakdown(currentMonth));

        insightsContainer.removeAll();
        List<Insight> insights = analyticsService.generateInsights(currentMonth);
        for (Insight insight : insights) {
            insightsContainer.add(createInsightItem(insight));
            insightsContainer.add(Box.createVerticalStrut(8));
        }

        recentTxContainer.removeAll();
        List<Transaction> all = transactionService.getAll();
        int limit = Math.min(5, all.size());
        for (int i = 0; i < limit; i++) {
            recentTxContainer.add(createRecentTxRow(all.get(i)));
            recentTxContainer.add(Box.createVerticalStrut(8));
        }

        revalidate();
        repaint();
    }

    private JPanel createInsightItem(Insight insight) {
        ColorUIResource bg;
        ColorUIResource fg;
        switch (insight.getSeverity()) {
            case POSITIVE -> {
                bg = AppTheme.SUCCESS_SOFT;
                fg = new ColorUIResource(6, 95, 70);
            }
            case WARNING -> {
                bg = AppTheme.DANGER_SOFT;
                fg = new ColorUIResource(153, 27, 27);
            }
            default -> {
                bg = AppTheme.PRIMARY_SOFT;
                fg = new ColorUIResource(55, 48, 163);
            }
        }

        RoundedPanel item = new RoundedPanel(10);
        item.setBackground(bg);
        item.setBorderColor(null);
        item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
        item.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        item.setMaximumSize(new DimensionUIResource(Integer.MAX_VALUE, 64));
        item.setAlignmentX(LEFT_ALIGNMENT);

        JLabel title = new JLabel(insight.getTitle());
        title.setFont(AppTheme.FONT_BODY_BOLD);
        title.setForeground(fg);

        JLabel msg = new JLabel(insight.getMessage());
        msg.setFont(AppTheme.FONT_SMALL);
        msg.setForeground(fg);

        item.add(title);
        item.add(Box.createVerticalStrut(2));
        item.add(msg);
        return item;
    }

    private JPanel createRecentTxRow(Transaction t) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new ColorUIResource(241, 245, 249)),
                BorderFactory.createEmptyBorder(0, 0, 6, 0)
        ));
        row.setMaximumSize(new DimensionUIResource(Integer.MAX_VALUE, 46));
        row.setAlignmentX(LEFT_ALIGNMENT);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        JLabel title = new JLabel(t.getTitle());
        title.setFont(AppTheme.FONT_BODY_BOLD);
        title.setForeground(AppTheme.TEXT_PRIMARY);
        JLabel meta = new JLabel(t.getCategory().getDisplayName() + " • " + t.getDate());
        meta.setFont(AppTheme.FONT_SMALL);
        meta.setForeground(AppTheme.TEXT_SECONDARY);
        left.add(title);
        left.add(meta);

        boolean isIncome = t.getType() == TransactionType.INCOME;
        JLabel amount = new JLabel((isIncome ? "+ " : "- ") + AppTheme.formatIdr(t.getAmount()));
        amount.setFont(AppTheme.FONT_BODY_BOLD);
        amount.setForeground(isIncome ? AppTheme.SUCCESS : AppTheme.DANGER);

        row.add(left);
        row.add(Box.createHorizontalGlue());
        row.add(amount);
        return row;
    }
}
