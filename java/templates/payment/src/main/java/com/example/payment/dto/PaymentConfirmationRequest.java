package com.example.payment.dto;

public record PaymentConfirmationRequest(
        String paymentId,
        String orderAwakeId,
        boolean isConfirmed) {
}
