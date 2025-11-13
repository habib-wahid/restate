package com.example.orderservice.dto;

import java.util.UUID;

public record OrderConfirmationRequest(
        UUID orderId,
        String orderAwakeId,
        boolean isConfirmed
) {
}
