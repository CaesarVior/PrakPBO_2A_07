package com.artisantz.model;

import java.math.BigDecimal;

public record MenuItem(
        long id,
        long categoryId,
        String categoryName,
        String name,
        BigDecimal price,
        String description,
        String variant,
        String status
) {
}
