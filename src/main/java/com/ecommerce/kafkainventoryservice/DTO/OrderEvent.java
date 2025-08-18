package com.ecommerce.kafkainventoryservice.DTO;

import java.util.UUID;

public record OrderEvent(
        UUID orderId,
        String customerEmail,
        long amountCents,
        String status  // always "PENDING" from Order Service
) {}