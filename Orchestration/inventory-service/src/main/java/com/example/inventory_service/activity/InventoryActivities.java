package com.example.inventory_service.activity;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface InventoryActivities {

    @ActivityMethod
    void deductInventory(Long orderId,Integer productId);

    @ActivityMethod
    void restoreInventory(Long orderId,Integer productId);
}
