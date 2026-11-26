package com.fintrack.service;

/**
 * Observer Pattern (ISP): Notifies interested UI panels when financial data changes.
 */
@FunctionalInterface
public interface TransactionObserver {
    void onDataChanged();
}
