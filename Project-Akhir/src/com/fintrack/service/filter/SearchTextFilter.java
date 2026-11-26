package com.fintrack.service.filter;

import com.fintrack.model.Transaction;

public class SearchTextFilter implements TransactionFilter {
    private final String query;

    public SearchTextFilter(String query) {
        this.query = query == null ? "" : query.trim().toLowerCase();
    }

    @Override
    public boolean matches(Transaction transaction) {
        if (query.isEmpty()) {
            return true;
        }
        return transaction.getTitle().toLowerCase().contains(query)
                || transaction.getNotes().toLowerCase().contains(query)
                || transaction.getCategory().getDisplayName().toLowerCase().contains(query);
    }
}
