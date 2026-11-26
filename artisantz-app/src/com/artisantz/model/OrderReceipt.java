package com.artisantz.model;

import java.math.BigDecimal;

public record OrderReceipt(
        long transactionId,
        String customerName,
        String tableCode,
        PaymentMethod paymentMethod,
        BigDecimal total,
        BigDecimal cashAmount,
        BigDecimal transferAmount,
        String transactionStatus
) {
}
