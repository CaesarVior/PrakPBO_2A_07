package com.artisantz.model;

import java.math.BigDecimal;
import java.util.List;

public record PaymentRequest(
        String customerName,
        String phoneNumber,
        String tableCode,
        PaymentMethod paymentMethod,
        BigDecimal cashAmount,
        List<CartItem> items,
        OrderSummary summary
) {
}
