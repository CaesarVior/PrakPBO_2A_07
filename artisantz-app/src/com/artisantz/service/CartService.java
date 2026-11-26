package com.artisantz.service;

import com.artisantz.model.CartItem;
import com.artisantz.model.MenuItem;
import com.artisantz.model.OrderSummary;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CartService {
    private final Map<Long, CartItem> items = new LinkedHashMap<>();
    private final List<Runnable> listeners = new ArrayList<>();
    private final TaxCalculator taxCalculator;

    public CartService(TaxCalculator taxCalculator) {
        this.taxCalculator = taxCalculator;
    }

    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    public void addOrIncrement(MenuItem menuItem, int delta) {
        if (delta <= 0) {
            return;
        }
        CartItem existing = items.get(menuItem.id());
        if (existing == null) {
            items.put(menuItem.id(), new CartItem(menuItem, delta, ""));
        } else {
            existing.setQuantity(existing.getQuantity() + delta);
        }
        notifyListeners();
    }

    public void decrement(long menuId) {
        CartItem existing = items.get(menuId);
        if (existing == null) {
            return;
        }
        int next = existing.getQuantity() - 1;
        if (next <= 0) {
            items.remove(menuId);
        } else {
            existing.setQuantity(next);
        }
        notifyListeners();
    }

    public void updateNote(long menuId, String note) {
        CartItem existing = items.get(menuId);
        if (existing != null) {
            existing.setNote(note);
        }
    }

    public int getQuantity(long menuId) {
        CartItem item = items.get(menuId);
        return item == null ? 0 : item.getQuantity();
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public OrderSummary getSummary() {
        BigDecimal subtotal = BigDecimal.ZERO;
        int totalQty = 0;
        for (CartItem item : items.values()) {
            subtotal = subtotal.add(item.getLineTotal());
            totalQty += item.getQuantity();
        }
        BigDecimal tax = taxCalculator.calculateTax(subtotal);
        BigDecimal total = subtotal.add(tax);
        return new OrderSummary(subtotal, tax, total, totalQty);
    }

    public void clear() {
        items.clear();
        notifyListeners();
    }

    private void notifyListeners() {
        for (Runnable listener : listeners) {
            listener.run();
        }
    }
}
