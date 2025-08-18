package com.ecommerce.kafkainventoryservice.Event;

import java.time.Instant;
import java.util.UUID;

public record OrderCreatedEvent(
        String type, String version, UUID orderId, String sku, int quantity,
        String customerEmail, long amountCents, Instant occurredAt
) {}
