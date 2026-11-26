package com.artisantz.repository;

import com.artisantz.model.OrderReceipt;
import com.artisantz.model.PaymentRequest;

public interface OrderRepository {
    OrderReceipt createOrder(PaymentRequest request);
}
