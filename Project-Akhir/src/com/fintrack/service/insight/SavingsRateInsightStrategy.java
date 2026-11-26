package com.fintrack.service.insight;

import com.fintrack.model.Budget;
import com.fintrack.model.Insight;
import com.fintrack.model.Transaction;
import com.fintrack.model.TransactionType;

import java.util.List;
import java.util.Optional;

public class SavingsRateInsightStrategy implements FinancialInsightStrategy {
    @Override
    public Optional<Insight> evaluate(List<Transaction> monthTransactions, List<Budget> budgets) {
        double income = monthTransactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount).sum();
        double expense = monthTransactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount).sum();

        if (income <= 0) {
            return Optional.of(new Insight(
                    "Belum Ada Pemasukan Bulan Ini",
                    "Catat pemasukan agar rasio tabungan dapat dihitung otomatis.",
                    Insight.Severity.INFO));
        }

        double rate = ((income - expense) / income) * 100.0;
        if (rate >= 25.0) {
            return Optional.of(new Insight(
                    String.format("Rasio Tabungan Sehat (%.1f%%)", rate),
                    "Pertahankan! Anda berhasil menyisihkan lebih dari 25% pendapatan bulan ini.",
                    Insight.Severity.POSITIVE));
        } else if (rate >= 10.0) {
            return Optional.of(new Insight(
                    String.format("Rasio Tabungan Cukup (%.1f%%)", rate),
                    "Coba tekan pengeluaran non-esensial agar rasio tabungan mencapai 25%.",
                    Insight.Severity.INFO));
        } else {
            return Optional.of(new Insight(
                    String.format("Peringatan Arus Kas (%.1f%%)", rate),
                    "Pengeluaran mendekati atau melebihi pemasukan bulan ini.",
                    Insight.Severity.WARNING));
        }
    }
}
