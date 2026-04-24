package com.example.inventory_service.dto;

import lombok.Data;

@Data
public class PaymentDto {
    private Long orderId;
    private Double amount;
    private Integer productId;
}
