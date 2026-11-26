package com.fintrack.model;

import java.util.Objects;

/**
 * SRP: Represents a monthly spending limit for a specific expense category.
 */
public class Budget implements Identifiable<Category> {
    private final Category category;
    private double monthlyLimit;

    public Budget(Category category, double monthlyLimit) {
        if (monthlyLimit <= 0) {
            throw new IllegalArgumentException("Batas anggaran harus lebih dari 0.");
        }
        this.category = Objects.requireNonNull(category);
        this.monthlyLimit = monthlyLimit;
    }

    @Override
    public Category getId() {
        return category;
    }

    public Category getCategory() {
        return category;
    }

    public double getMonthlyLimit() {
        return monthlyLimit;
    }

    public void setMonthlyLimit(double monthlyLimit) {
        if (monthlyLimit <= 0) {
            throw new IllegalArgumentException("Batas anggaran harus lebih dari 0.");
        }
        this.monthlyLimit = monthlyLimit;
    }
}
