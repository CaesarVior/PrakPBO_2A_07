package com.fintrack.service;

import com.fintrack.model.Budget;
import com.fintrack.model.Category;
import com.fintrack.model.Transaction;
import com.fintrack.model.TransactionType;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.TransactionRepository;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * SRP + DIP: Manages monthly category budgets and calculates usage.
 */
public class BudgetService {
    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final List<TransactionObserver> observers = new ArrayList<>();

    public BudgetService(BudgetRepository budgetRepository, TransactionRepository transactionRepository) {
        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
    }

    public void addObserver(TransactionObserver observer) {
        observers.add(observer);
    }

    private void notifyObservers() {
        for (TransactionObserver observer : observers) {
            observer.onDataChanged();
        }
    }

    public List<Budget> getAllBudgets() {
        return budgetRepository.findAll();
    }

    public void updateLimit(Category category, double newLimit) {
        budgetRepository.save(new Budget(category, newLimit));
        notifyObservers();
    }

    public Map<Category, Double> getMonthlySpendingByCategory(YearMonth month) {
        return transactionRepository.findByMonth(month).stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }
}
