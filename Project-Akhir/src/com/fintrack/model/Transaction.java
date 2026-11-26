package com.fintrack.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * SRP: Pure domain entity representing a single financial transaction.
 */
public class Transaction implements Identifiable<String> {
    private final String id;
    private String title;
    private double amount;
    private TransactionType type;
    private Category category;
    private LocalDate date;
    private String notes;

    public Transaction(String title, double amount, TransactionType type,
                       Category category, LocalDate date, String notes) {
        this(UUID.randomUUID().toString(), title, amount, type, category, date, notes);
    }

    public Transaction(String id, String title, double amount, TransactionType type,
                       Category category, LocalDate date, String notes) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Nominal transaksi harus lebih dari 0.");
        }
        this.id = Objects.requireNonNull(id, "ID tidak boleh null");
        this.title = Objects.requireNonNull(title, "Judul tidak boleh null");
        this.amount = amount;
        this.type = Objects.requireNonNull(type, "Tipe transaksi tidak boleh null");
        this.category = Objects.requireNonNull(category, "Kategori tidak boleh null");
        this.date = Objects.requireNonNull(date, "Tanggal tidak boleh null");
        this.notes = notes == null ? "" : notes;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = Objects.requireNonNull(title);
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Nominal transaksi harus lebih dari 0.");
        }
        this.amount = amount;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = Objects.requireNonNull(type);
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = Objects.requireNonNull(category);
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = Objects.requireNonNull(date);
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes;
    }
}
