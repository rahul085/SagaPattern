package com.example.inventory_service.activity;

import com.example.inventory_service.entity.Inventory;
import com.example.inventory_service.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryActivitiesImpl implements InventoryActivities{
    private final InventoryRepository inventoryRepository;

    @Override
    public void deductInventory(Long orderId, Integer productId) {
        System.out.println("Checking inventory for Product: " + productId + " (Order: " + orderId + ")");
        Inventory inventory = inventoryRepository.findByProductId(productId).orElseThrow(() ->
                new RuntimeException("Product not found"));
        // For demonstration, let's pretend productId 101 has stock, and productId 999 is out of stock.
        boolean isStockAvailable=(productId!=999);
        if (!isStockAvailable) {
            throw new RuntimeException("Out of Stock for Product: " + productId);
        }
        inventory.setAvailableQuantity(inventory.getAvailableQuantity()-1);
        inventoryRepository.save(inventory);

        System.out.println("Inventory DEDUCTED successfully.");

    }

    @Override
    public void restoreInventory(Long orderId, Integer productId) {
        System.out.println("Compensating Transaction: Restoring inventory for Product: " + productId);


        Inventory inventory = inventoryRepository.findByProductId(productId).orElseThrow(() ->
                new RuntimeException("Product not found"));
        inventory.setAvailableQuantity(inventory.getAvailableQuantity()+1);
        inventoryRepository.save(inventory);
    }
}
