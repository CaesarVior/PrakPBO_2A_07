package com.fintrack.service.filter;

import com.fintrack.model.Category;
import com.fintrack.model.Transaction;

public class CategoryFilter implements TransactionFilter {
    private final Category category;

    public CategoryFilter(Category category) {
        this.category = category;
    }

    @Override
    public boolean matches(Transaction transaction) {
        return category == null || transaction.getCategory() == category;
    }
}
