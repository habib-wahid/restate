package com.example.restatestarter.request;

import java.util.UUID;

public record OrderConfirmationRequest(
        UUID orderId,
        String orderAwakeId,
        boolean isConfirmed
) {
}
