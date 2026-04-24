package com.example.order_service.consumer;

import com.example.order_service.entity.Order;
import com.example.order_service.repository.OrderRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SagaResultConsumer {
    private final OrderRepository orderRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "payment-events",groupId = "order-group")
    public void consumePaymentEvent(String message){
        try{
            JsonNode jsonNode=objectMapper.readTree(message);
            String eventType = jsonNode.get("eventType").asText();

            if("PAYMENT_FAILED".equals(eventType)){
                Long orderId=jsonNode.get("paymentDto").get("orderId").asLong();
                updateOrderStatus(orderId,"FAILED");
                System.out.println("Order "+orderId+" failed due to payment rejection!");
            }
        } catch (JsonMappingException e) {
            throw new RuntimeException(e);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @KafkaListener(topics = "inventory-events",groupId = "order-group")
    public void consumeInventoryEvent(String message){
        try{
            JsonNode jsonNode=objectMapper.readTree(message);
            String eventType=jsonNode.get("eventType").asText();
            Long orderId=jsonNode.get("inventoryDto").get("orderId").asLong();

            if("INVENTORY_SUCCESS".equals(eventType)){
                updateOrderStatus(orderId,"COMPLETED");
                System.out.println("Order " + orderId + " COMPLETED successfully!");
            } else if("INVENTORY_FAILED".equals(eventType)){
                updateOrderStatus(orderId,"FAILED");
                System.out.println("Order " + orderId + " FAILED due to out of stock!");

            }
        } catch (JsonMappingException e) {
            throw new RuntimeException(e);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }



    private void updateOrderStatus(Long orderId,String status){
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        if(orderOptional.isPresent()){
            Order order=orderOptional.get();
            order.setOrderStatus(status);
            orderRepository.save(order);
        }


    }
}
