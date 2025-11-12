package com.example.orderservice.dto;

import java.util.UUID;

public record OrderRequest(
        UUID orderId,
        String customerName,
        String orderAwakeId,
        boolean isConfirmed
) {
}
