package com.example.payment_service.consumer;

import com.example.payment_service.dto.OrderDto;
import com.example.payment_service.dto.OrderEvent;
import com.example.payment_service.entity.Payment;
import com.example.payment_service.repository.PaymentRepository;
import com.example.payment_service.service.PaymentService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class SagaEventsConsumer {
    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "order-events",groupId = "payment-group")
    public void consumeOrderEvent(String message){
   try{
       JsonNode jsonNode=objectMapper.readTree(message);
       if("ORDER_CREATED".equals(jsonNode.get("eventType").asText())){
           OrderDto orderDto=new OrderDto();
           orderDto.setOrderId(jsonNode.get("orderDto").get("orderId").asLong());
           orderDto.setProductId(jsonNode.get("orderDto").get("productId").asInt());
           orderDto.setPrice(jsonNode.get("orderDto").get("price").asDouble());

           OrderEvent orderEvent=new OrderEvent("ORDER_CREATED",orderDto);
           paymentService.processPayments(orderEvent);
       }
   } catch (JsonMappingException e) {
   } catch (JsonProcessingException e) {
       throw new RuntimeException(e);
   }


    }

    @KafkaListener(topics = "inventory-events", groupId = "payment-group")
    public void consumeInventoryEvent(String message) {
        // 1. This print statement is crucial! It shows us the broken message.
        System.out.println("RAW INVENTORY EVENT RECEIVED: " + message);

        try {
            JsonNode jsonNode = objectMapper.readTree(message);

            if (jsonNode.has("eventType")) {
                String eventType = jsonNode.get("eventType").asText();

                if ("INVENTORY_FAILED".equals(eventType)) {
                    if (jsonNode.has("inventoryDto") && !jsonNode.get("inventoryDto").isNull()) {
                        Long orderId = jsonNode.get("inventoryDto").get("orderId").asLong();

                        List<Payment> payments = paymentRepository.findAll();
                        for (Payment payment : payments) {
                            if (payment.getOrderId().equals(orderId) && "SUCCESS".equals(payment.getStatus())) {
                                payment.setStatus("REFUNDED");
                                paymentRepository.save(payment);
                                System.out.println("Compensating Transaction: Payment for Order " + orderId + " has been REFUNDED.");
                                break;
                            }
                        }
                    } else {
                        System.err.println("CRITICAL: inventoryDto is missing!");
                    }
                }
            }

        } catch (Exception e) {
            // 2. This catch block STOPS the infinite retry loop!
            System.err.println("Caught the error! Kafka will now move on. Error: " + e.getMessage());
        }
    }
}
