package com.example.inventory_service.service;

import com.example.inventory_service.dto.InventoryDto;
import com.example.inventory_service.dto.InventoryEvent;
import com.example.inventory_service.dto.PaymentEvent;
import com.example.inventory_service.entity.Inventory;
import com.example.inventory_service.publisher.InventoryPublisher;
import com.example.inventory_service.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.LinkOption;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final InventoryPublisher inventoryPublisher;

    @Transactional
    public void processInventory(PaymentEvent paymentEvent){
        Integer productId=paymentEvent.getPaymentDto().getProductId();
        Long orderId=paymentEvent.getPaymentDto().getOrderId();
        Inventory inventory = inventoryRepository.findByProductId(productId);

        boolean isStockAvailable=false;

        if(inventory!=null && inventory.getAvailableQuantity()>0){
            inventory.setAvailableQuantity(inventory.getAvailableQuantity()-1);
            inventoryRepository.save(inventory);
            isStockAvailable=true;
        }

        InventoryDto inventoryDto=new InventoryDto(orderId,productId);
        String eventType=isStockAvailable?"INVENTORY_SUCCESS":"INVENTORY_FAILED";


        InventoryEvent inventoryEvent=new InventoryEvent(eventType,inventoryDto);
        inventoryPublisher.sendInventoryEvent(inventoryEvent);



    }
}
