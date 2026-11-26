package com.fintrack.repository.memory;

import com.fintrack.model.Transaction;
import com.fintrack.repository.TransactionRepository;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class InMemoryTransactionRepository
        extends InMemoryRepository<Transaction, String>
        implements TransactionRepository {

    @Override
    public List<Transaction> findAll() {
        return super.findAll().stream()
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public List<Transaction> findByMonth(YearMonth month) {
        return storage.values().stream()
                .filter(t -> YearMonth.from(t.getDate()).equals(month))
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .collect(Collectors.toList());
    }
}
