package com.fintrack.service.insight;

import com.fintrack.model.Budget;
import com.fintrack.model.Category;
import com.fintrack.model.Insight;
import com.fintrack.model.Transaction;
import com.fintrack.model.TransactionType;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class BudgetHealthInsightStrategy implements FinancialInsightStrategy {
    @Override
    public Optional<Insight> evaluate(List<Transaction> monthTransactions, List<Budget> budgets) {
        Map<Category, Double> spentByCat = monthTransactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(Transaction::getCategory, Collectors.summingDouble(Transaction::getAmount)));

        long overBudgetCount = budgets.stream()
                .filter(b -> spentByCat.getOrDefault(b.getCategory(), 0.0) > b.getMonthlyLimit())
                .count();

        if (overBudgetCount > 0) {
            return Optional.of(new Insight(
                    overBudgetCount + " Kategori Melebihi Anggaran",
                    "Periksa halaman Anggaran & Target untuk meninjau batas pengeluaran.",
                    Insight.Severity.WARNING));
        }

        return Optional.of(new Insight(
                "Semua Anggaran Terkendali",
                "Seluruh kategori pengeluaran masih berada di bawah batas bulanan.",
                Insight.Severity.POSITIVE));
    }
}
