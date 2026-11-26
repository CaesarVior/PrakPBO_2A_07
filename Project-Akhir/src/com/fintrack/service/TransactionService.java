package com.fintrack.service;

import com.fintrack.model.Transaction;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.service.filter.TransactionFilter;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * SRP + DIP: Manages transaction lifecycle, filtering, and observer notifications.
 */
public class TransactionService {
    private final TransactionRepository repository;
    private final List<TransactionObserver> observers = new ArrayList<>();

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    public void addObserver(TransactionObserver observer) {
        observers.add(observer);
    }

    private void notifyObservers() {
        for (TransactionObserver observer : observers) {
            observer.onDataChanged();
        }
    }

    public Transaction save(Transaction transaction) {
        Transaction saved = repository.save(transaction);
        notifyObservers();
        return saved;
    }

    public boolean delete(String id) {
        boolean removed = repository.deleteById(id);
        if (removed) {
            notifyObservers();
        }
        return removed;
    }

    public List<Transaction> getAll() {
        return repository.findAll();
    }

    public List<Transaction> getByMonth(YearMonth month) {
        return repository.findByMonth(month);
    }

    public List<Transaction> search(TransactionFilter filter) {
        return repository.findAll().stream()
                .filter(filter::matches)
                .collect(Collectors.toList());
    }
}
