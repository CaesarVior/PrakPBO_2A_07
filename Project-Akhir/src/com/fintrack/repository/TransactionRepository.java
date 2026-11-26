package com.fintrack.repository;

import com.fintrack.model.Transaction;
import java.time.YearMonth;
import java.util.List;

public interface TransactionRepository extends Repository<Transaction, String> {
    List<Transaction> findByMonth(YearMonth month);
}
