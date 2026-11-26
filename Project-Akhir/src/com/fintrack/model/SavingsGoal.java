package com.fintrack.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * SRP: Represents a personal savings target.
 */
public class SavingsGoal implements Identifiable<String> {
    private final String id;
    private String name;
    private double targetAmount;
    private double currentAmount;
    private LocalDate targetDate;

    public SavingsGoal(String name, double targetAmount, double currentAmount, LocalDate targetDate) {
        this(UUID.randomUUID().toString(), name, targetAmount, currentAmount, targetDate);
    }

    public SavingsGoal(String id, String name, double targetAmount, double currentAmount, LocalDate targetDate) {
        if (targetAmount <= 0) {
            throw new IllegalArgumentException("Target tabungan harus lebih dari 0.");
        }
        if (currentAmount < 0) {
            throw new IllegalArgumentException("Saldo tabungan tidak boleh negatif.");
        }
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.targetAmount = targetAmount;
        this.currentAmount = currentAmount;
        this.targetDate = Objects.requireNonNull(targetDate);
    }

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public double getTargetAmount() {
        return targetAmount;
    }

    public void setTargetAmount(double targetAmount) {
        this.targetAmount = targetAmount;
    }

    public double getCurrentAmount() {
        return currentAmount;
    }

    public void addDeposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Setoran harus lebih dari 0.");
        }
        this.currentAmount += amount;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public double getProgressPercentage() {
        return Math.min(100.0, (currentAmount / targetAmount) * 100.0);
    }

    public boolean isCompleted() {
        return currentAmount >= targetAmount;
    }
}
