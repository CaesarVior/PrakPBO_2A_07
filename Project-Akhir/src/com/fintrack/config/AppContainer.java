package com.fintrack.config;

import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.GoalRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.memory.DummyDataSeeder;
import com.fintrack.repository.memory.InMemoryBudgetRepository;
import com.fintrack.repository.memory.InMemoryGoalRepository;
import com.fintrack.repository.memory.InMemoryTransactionRepository;
import com.fintrack.service.AnalyticsService;
import com.fintrack.service.BudgetService;
import com.fintrack.service.GoalService;
import com.fintrack.service.TransactionService;
import com.fintrack.service.export.CsvReportExporter;
import com.fintrack.service.export.ReportExporter;
import com.fintrack.service.insight.BudgetHealthInsightStrategy;
import com.fintrack.service.insight.FinancialInsightStrategy;
import com.fintrack.service.insight.SavingsRateInsightStrategy;
import com.fintrack.service.insight.TopExpenseCategoryStrategy;
import com.fintrack.ui.MainFrame;
import com.fintrack.ui.panels.BudgetsGoalsPanel;
import com.fintrack.ui.panels.DashboardPanel;
import com.fintrack.ui.panels.TransactionsPanel;
import com.fintrack.ui.panels.ViewPanel;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DIP Composition Root: Wires abstractions to concrete implementations in one place.
 */
public class AppContainer {
    private final TransactionService transactionService;
    private final BudgetService budgetService;
    private final GoalService goalService;
    private final AnalyticsService analyticsService;
    private final ReportExporter reportExporter;

    public AppContainer() {
        TransactionRepository txRepo = new InMemoryTransactionRepository();
        BudgetRepository budgetRepo = new InMemoryBudgetRepository();
        GoalRepository goalRepo = new InMemoryGoalRepository();

        DummyDataSeeder.seed(txRepo, budgetRepo, goalRepo);

        List<FinancialInsightStrategy> strategies = List.of(
                new SavingsRateInsightStrategy(),
                new TopExpenseCategoryStrategy(),
                new BudgetHealthInsightStrategy()
        );

        this.transactionService = new TransactionService(txRepo);
        this.budgetService = new BudgetService(budgetRepo, txRepo);
        this.goalService = new GoalService(goalRepo);
        this.analyticsService = new AnalyticsService(txRepo, budgetRepo, strategies);
        this.reportExporter = new CsvReportExporter();
    }

    public MainFrame createMainFrame() {
        DashboardPanel dashboardPanel = new DashboardPanel(analyticsService, transactionService);
        TransactionsPanel transactionsPanel = new TransactionsPanel(transactionService, reportExporter);
        BudgetsGoalsPanel budgetsGoalsPanel = new BudgetsGoalsPanel(budgetService, goalService);

        // Register reactive observers
        transactionService.addObserver(dashboardPanel);
        transactionService.addObserver(transactionsPanel);
        transactionService.addObserver(budgetsGoalsPanel);
        budgetService.addObserver(budgetsGoalsPanel);
        budgetService.addObserver(dashboardPanel);
        goalService.addObserver(budgetsGoalsPanel);

        Map<String, ViewPanel> views = new LinkedHashMap<>();
        views.put("dashboard", dashboardPanel);
        views.put("transactions", transactionsPanel);
        views.put("budgets", budgetsGoalsPanel);

        return new MainFrame(views);
    }

    public TransactionService getTransactionService() {
        return transactionService;
    }

    public AnalyticsService getAnalyticsService() {
        return analyticsService;
    }

    public BudgetService getBudgetService() {
        return budgetService;
    }

    public GoalService getGoalService() {
        return goalService;
    }

    public ReportExporter getReportExporter() {
        return reportExporter;
    }
}
