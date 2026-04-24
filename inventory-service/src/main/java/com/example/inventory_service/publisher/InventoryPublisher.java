package com.example.inventory_service.publisher;

import com.example.inventory_service.dto.InventoryEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryPublisher {
    private final KafkaTemplate<String, InventoryEvent> kafkaTemplate;

    public void sendInventoryEvent(InventoryEvent inventoryEvent){
        kafkaTemplate.sendDefault(inventoryEvent);
    }
}
