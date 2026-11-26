package com.fintrack.model;

public enum Category {
    SALARY("Gaji & Bonus", TransactionType.INCOME),
    FREELANCE("Freelance", TransactionType.INCOME),
    INVESTMENT("Investasi", TransactionType.INCOME),
    FOOD("Makanan & Minuman", TransactionType.EXPENSE),
    TRANSPORT("Transportasi", TransactionType.EXPENSE),
    HOUSING("Tempat Tinggal", TransactionType.EXPENSE),
    ENTERTAINMENT("Hiburan", TransactionType.EXPENSE),
    UTILITIES("Tagihan & Utilitas", TransactionType.EXPENSE),
    EDUCATION("Pendidikan", TransactionType.EXPENSE),
    OTHER("Lainnya", TransactionType.EXPENSE);

    private final String displayName;
    private final TransactionType defaultType;

    Category(String displayName, TransactionType defaultType) {
        this.displayName = displayName;
        this.defaultType = defaultType;
    }

    public String getDisplayName() {
        return displayName;
    }

    public TransactionType getDefaultType() {
        return defaultType;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
