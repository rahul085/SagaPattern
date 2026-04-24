package com.example.inventory_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PaymentEvent {
    private String eventType;
    private PaymentDto paymentDto;
}
