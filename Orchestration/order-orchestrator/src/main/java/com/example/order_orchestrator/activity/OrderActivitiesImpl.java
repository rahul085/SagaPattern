package com.example.order_orchestrator.activity;

import com.example.order_orchestrator.entity.Order;
import com.example.order_orchestrator.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderActivitiesImpl implements OrderActivities{
    private final OrderRepository orderRepository;
    @Override
    public void updateOrderStatus(Long orderId, String status) {
        System.out.println("Updating Order " + orderId + " status to: " + status);
        Order order = orderRepository.findById(orderId).orElseThrow(() ->
                new RuntimeException("Order with orderId " + orderId + " not found..."));
        order.setOrderStatus(status);
        orderRepository.save(order);
    }
}
