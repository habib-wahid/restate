package com.example.restatestarter.request;

public record PaymentResult(
        String paymentId,
        Double totalPrice,
        boolean isConfirmed
) {
}
