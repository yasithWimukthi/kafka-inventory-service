package com.ecommerce.kafkainventoryservice.Service;

import com.ecommerce.kafkainventoryservice.Event.InventoryResultEvent;
import com.ecommerce.kafkainventoryservice.Event.OrderCreatedEvent;
import com.ecommerce.kafkainventoryservice.Repository.InventoryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;

@Service
public class InventoryService {

    private final InventoryRepository repo;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    @Value("${app.topic.orders:orders.v1}")
    private String ordersTopic; // not used here; only for clarity
    @Value("${app.topic.inventoryResults:inventory-events.v1}")
    private String resultsTopic;

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    public InventoryService(InventoryRepository repo, KafkaTemplate<String,String> kafka, ObjectMapper mapper) {
        this.repo = repo; this.kafka = kafka; this.mapper = mapper;
    }

    @RetryableTopic(
            attempts = "3",
            backoff = @Backoff(delay = 5000),
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE
    )
    @KafkaListener(topics = "orders.v1", groupId = "inventory-service-group")
    @SendTo("orders.v1.DLQ")
    public void onOrderCreated(String payload) throws Exception {
        log.info("Received event: {}", payload);
        try {
            log.info("Processed OrderCreatedEvent: {}", payload);
            OrderCreatedEvent e = mapper.readValue(payload, OrderCreatedEvent.class);
            var inv = repo.findBySku(e.sku()).orElse(null);

            String status, reason = null;
            if (inv != null && inv.getQuantity() >= e.quantity()) {
                inv.setQuantity(inv.getQuantity() - e.quantity());
                repo.save(inv);
                status = "CONFIRMED";
            } else {
                status = "REJECTED";
                reason = (inv == null) ? "SKU_NOT_FOUND" : "INSUFFICIENT_STOCK";
            }

            InventoryResultEvent out = new InventoryResultEvent(
                    "inventory.reservation","v1", e.orderId(), e.sku(), e.quantity(),
                    status, reason, Instant.now()
            );
            kafka.send(resultsTopic, e.orderId().toString(), mapper.writeValueAsString(out));
        } catch (Exception ex) {
            log.warn("Skipping invalid payload: {}", payload, ex);
        }
    }
}

