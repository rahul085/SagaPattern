package com.example.order_orchestrator.dto;

import lombok.Data;

@Data
public class OrderRequest {
    private Integer productId;
    private Double price;
}
