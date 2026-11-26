package com.artisantz.service;

import com.artisantz.model.MenuItem;

import java.util.List;
import java.util.Locale;

public class MenuFilterService {
    public List<MenuItem> filter(List<MenuItem> allItems, String query) {
        if (query == null || query.isBlank()) {
            return allItems;
        }
        String q = query.trim().toLowerCase(Locale.ROOT);
        return allItems.stream()
                .filter(item -> containsIgnoreCase(item.name(), q)
                        || containsIgnoreCase(item.categoryName(), q)
                        || containsIgnoreCase(item.description(), q))
                .toList();
    }

    private boolean containsIgnoreCase(String value, String lowerQuery) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(lowerQuery);
    }
}
