package com.artisantz.model;

import java.math.BigDecimal;

public record OrderSummary(
        BigDecimal subtotal,
        BigDecimal tax,
        BigDecimal total,
        int totalItems
) {
}
