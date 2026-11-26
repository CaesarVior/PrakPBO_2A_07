package com.fintrack.service.filter;

import com.fintrack.model.Transaction;
import com.fintrack.model.TransactionType;

public class TypeFilter implements TransactionFilter {
    private final TransactionType type;

    public TypeFilter(TransactionType type) {
        this.type = type;
    }

    @Override
    public boolean matches(Transaction transaction) {
        return type == null || transaction.getType() == type;
    }
}
