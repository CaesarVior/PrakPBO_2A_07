package com.fintrack.service.filter;

import com.fintrack.model.Transaction;

import java.util.ArrayList;
import java.util.List;

/**
 * Composite Pattern + OCP: Combines multiple TransactionFilter rules with AND logic.
 */
public class CompositeFilter implements TransactionFilter {
    private final List<TransactionFilter> filters = new ArrayList<>();

    public CompositeFilter add(TransactionFilter filter) {
        if (filter != null) {
            filters.add(filter);
        }
        return this;
    }

    @Override
    public boolean matches(Transaction transaction) {
        for (TransactionFilter filter : filters) {
            if (!filter.matches(transaction)) {
                return false;
            }
        }
        return true;
    }
}
