package com.fintrack.service.filter;

import com.fintrack.model.Transaction;

/**
 * OCP: Open for extension (new filter criteria), closed for modification.
 */
@FunctionalInterface
public interface TransactionFilter {
    boolean matches(Transaction transaction);
}
