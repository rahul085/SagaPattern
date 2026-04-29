package com.example.order_orchestrator.repository;

import com.example.order_orchestrator.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order,Long> {
}
