package com.ecommerce.kafkainventoryservice.Repository;

import com.ecommerce.kafkainventoryservice.Entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface InventoryRepository extends JpaRepository<Inventory, UUID> {
    Optional<Inventory> findBySku(String sku);
}