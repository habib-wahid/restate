package com.example.payment.dto;

import java.util.UUID;

public record PaymentRequest(
        UUID paymentId,
        Double amount,
        String orderAwakeId,
        boolean isConfirmed
) {
}
