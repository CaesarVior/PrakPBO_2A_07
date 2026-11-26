package com.fintrack.service.insight;

import com.fintrack.model.Budget;
import com.fintrack.model.Category;
import com.fintrack.model.Insight;
import com.fintrack.model.Transaction;
import com.fintrack.model.TransactionType;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class TopExpenseCategoryStrategy implements FinancialInsightStrategy {
    private static final NumberFormat IDR = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    @Override
    public Optional<Insight> evaluate(List<Transaction> monthTransactions, List<Budget> budgets) {
        Map<Category, Double> totals = monthTransactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(Transaction::getCategory, Collectors.summingDouble(Transaction::getAmount)));

        return totals.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> new Insight(
                        "Pengeluaran Terbesar: " + entry.getKey().getDisplayName(),
                        "Total mencapai " + IDR.format(entry.getValue()) + " pada bulan berjalan.",
                        Insight.Severity.INFO));
    }
}
