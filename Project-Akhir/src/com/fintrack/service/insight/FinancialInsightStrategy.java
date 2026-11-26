package com.fintrack.service.insight;

import com.fintrack.model.Budget;
import com.fintrack.model.Insight;
import com.fintrack.model.Transaction;

import java.util.List;
import java.util.Optional;

/**
 * OCP + Strategy Pattern: Each strategy evaluates financial data to produce an Insight.
 * New insight rules can be added without modifying AnalyticsService.
 */
public interface FinancialInsightStrategy {
    Optional<Insight> evaluate(List<Transaction> monthTransactions, List<Budget> budgets);
}
