package com.artisantz.service;

import com.artisantz.model.CartItem;
import com.artisantz.model.OrderReceipt;
import com.artisantz.model.OrderSummary;
import com.artisantz.model.PaymentMethod;
import com.artisantz.model.PaymentRequest;
import com.artisantz.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.List;

public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public OrderReceipt submitOrder(
            String customerName,
            String phoneNumber,
            String tableCode,
            PaymentMethod paymentMethod,
            BigDecimal cashAmount,
            List<CartItem> items,
            OrderSummary summary
    ) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Keranjang pesanan masih kosong.");
        }
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Nama customer wajib diisi.");
        }
        if (tableCode == null || tableCode.isBlank()) {
            throw new IllegalArgumentException("Nomor meja wajib diisi.");
        }
        BigDecimal total = summary.total();
        BigDecimal safeCash = cashAmount == null ? BigDecimal.ZERO : cashAmount;
        if (paymentMethod == PaymentMethod.SPLIT_PAYMENT) {
            if (safeCash.compareTo(BigDecimal.ZERO) <= 0 || safeCash.compareTo(total) >= 0) {
                throw new IllegalArgumentException("Jumlah tunai split payment harus lebih dari Rp 0 dan kurang dari total.");
            }
        }

        PaymentRequest request = new PaymentRequest(
                customerName.trim(),
                phoneNumber == null ? "" : phoneNumber.trim(),
                tableCode.trim(),
                paymentMethod,
                safeCash,
                items,
                summary
        );
        return orderRepository.createOrder(request);
    }
}
