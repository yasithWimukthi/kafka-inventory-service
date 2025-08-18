package com.ecommerce.kafkainventoryservice.DTO;

import java.util.UUID;

public record InventoryEvent(
        UUID orderId,
        String status  // "CONFIRMED" or "REJECTED"
) {}