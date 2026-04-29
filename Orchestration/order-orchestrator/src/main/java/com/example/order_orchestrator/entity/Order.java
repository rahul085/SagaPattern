package com.example.order_orchestrator.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "OrdersOrchestrator")
public class Order {
    @Id
    @SequenceGenerator(name = "OrderSeq",allocationSize = 1,initialValue = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE,generator = "OrderSeq")
    private Long id;
    private Integer productId;
    private Double price;
    private String orderStatus;

}
