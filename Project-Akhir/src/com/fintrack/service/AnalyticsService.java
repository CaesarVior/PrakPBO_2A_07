package com.fintrack.service;

import com.fintrack.model.Budget;
import com.fintrack.model.Category;
import com.fintrack.model.Insight;
import com.fintrack.model.Transaction;
import com.fintrack.model.TransactionType;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.service.insight.FinancialInsightStrategy;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * SRP + OCP + DIP: Computes aggregated financial metrics, chart datasets,
 * and delegates insight generation to FinancialInsightStrategy implementations.
 */
public class AnalyticsService {
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final List<FinancialInsightStrategy> insightStrategies;

    public AnalyticsService(TransactionRepository transactionRepository,
                            BudgetRepository budgetRepository,
                            List<FinancialInsightStrategy> insightStrategies) {
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
        this.insightStrategies = insightStrategies;
    }

    public double getTotalBalance() {
        double income = transactionRepository.findAll().stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount).sum();
        double expense = transactionRepository.findAll().stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount).sum();
        return income - expense;
    }

    public double getMonthlyIncome(YearMonth month) {
        return transactionRepository.findByMonth(month).stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount).sum();
    }

    public double getMonthlyExpense(YearMonth month) {
        return transactionRepository.findByMonth(month).stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount).sum();
    }

    public double getSavingsRate(YearMonth month) {
        double income = getMonthlyIncome(month);
        if (income <= 0) {
            return 0.0;
        }
        double expense = getMonthlyExpense(month);
        return ((income - expense) / income) * 100.0;
    }

    public Map<Category, Double> getExpenseBreakdown(YearMonth month) {
        return transactionRepository.findByMonth(month).stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }

    public Map<YearMonth, double[]> getMonthlyCashflowHistory(int monthsBack) {
        Map<YearMonth, double[]> result = new LinkedHashMap<>();
        YearMonth current = YearMonth.now();
        for (int i = monthsBack - 1; i >= 0; i--) {
            YearMonth ym = current.minusMonths(i);
            result.put(ym, new double[]{getMonthlyIncome(ym), getMonthlyExpense(ym)});
        }
        return result;
    }

    public List<Insight> generateInsights(YearMonth month) {
        List<Transaction> txs = transactionRepository.findByMonth(month);
        List<Budget> budgets = budgetRepository.findAll();
        List<Insight> insights = new ArrayList<>();
        for (FinancialInsightStrategy strategy : insightStrategies) {
            Optional<Insight> insight = strategy.evaluate(txs, budgets);
            insight.ifPresent(insights::add);
        }
        return insights;
    }
}
