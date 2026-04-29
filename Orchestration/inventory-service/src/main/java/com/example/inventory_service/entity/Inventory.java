package com.example.inventory_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "INVENTORY_ORCHESTRATOR")
public class Inventory {

    @Id
    @SequenceGenerator(name = "InvSeq",allocationSize = 1,initialValue = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE,generator = "InvSeq")
    private Long id;
    private Integer productId;
    private Integer availableQuantity;
}