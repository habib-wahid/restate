package com.example.restatestarter.request;

import java.util.UUID;

public record PaymentRequest(
        UUID paymentId,
        Double amount,
        String orderAwakeId,
        boolean isConfirmed
) {
}
