package com.artisantz.model;

public enum PaymentMethod {
    TRANSFER_BCA("Transfer Bank", "Transfer ke BCA"),
    TUNAI("Tunai", "Bayar di kasir"),
    SPLIT_PAYMENT("Split Payment", "Sebagian tunai di kasir, sisanya transfer");

    private final String title;
    private final String subtitle;

    PaymentMethod(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }
}
