package com.example.restatestarter.request;

import java.util.UUID;

public record PaymentConfirmationRequest(
        String paymentId,
        String orderAwakeId,
        boolean isConfirmed
) {
}
