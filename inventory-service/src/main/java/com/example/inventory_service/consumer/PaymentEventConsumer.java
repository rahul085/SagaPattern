package com.example.inventory_service.consumer;

import com.example.inventory_service.dto.PaymentDto;
import com.example.inventory_service.dto.PaymentEvent;
import com.example.inventory_service.service.InventoryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class PaymentEventConsumer {

    private final InventoryService inventoryService;
    private final ObjectMapper objectMapper;
    @KafkaListener(topics = "payment-events",groupId = "inventory-group")
    public void consumePaymentEvent(String message){
    try{
        JsonNode jsonNode=objectMapper.readTree(message);
        String eventType=jsonNode.get("eventType").asText();
        System.out.println("Received Event Type: " + eventType);

        if("PAYMENT_SUCCESSFUL".equals(eventType)){
            PaymentDto paymentDto=new PaymentDto();
            paymentDto.setOrderId(jsonNode.get("paymentDto").get("orderId").asLong());
            paymentDto.setAmount(jsonNode.get("paymentDto").get("amount").asDouble());
            paymentDto.setProductId(jsonNode.get("paymentDto").get("productId").asInt());
            PaymentEvent paymentEvent=new PaymentEvent(eventType,paymentDto);

            inventoryService.processInventory(paymentEvent);
        }

    } catch (JsonMappingException e) {
        throw new RuntimeException(e);
    } catch (JsonProcessingException e) {
        throw new RuntimeException(e);
    }
    }
}
