package com.example.restatestarter.request;

public record OrderResult(
        String orderId,
        Double totalPrice,
        boolean isConfirmed
) {
}
