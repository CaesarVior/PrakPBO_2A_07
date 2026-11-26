package com.artisantz.model;

import java.math.BigDecimal;

public class CartItem {
    private final MenuItem menuItem;
    private int quantity;
    private String note;

    public CartItem(MenuItem menuItem, int quantity, String note) {
        this.menuItem = menuItem;
        this.quantity = quantity;
        this.note = note == null ? "" : note;
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note == null ? "" : note;
    }

    public BigDecimal getLineTotal() {
        return menuItem.price().multiply(BigDecimal.valueOf(quantity));
    }
}
