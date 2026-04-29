package com.example.payment_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "PAYMENTS_ORCHESTRATOR")
public class Payment {

    @Id
    @SequenceGenerator(name = "PaymentSeq",allocationSize = 1,initialValue =1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE,generator = "PaymentSeq")
    private Long id;
    private Long orderId;
    private Double amount;
    private String status;
}
