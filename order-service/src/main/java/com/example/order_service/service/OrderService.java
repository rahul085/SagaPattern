package com.example.order_service.service;

import com.example.order_service.dto.OrderDto;
import com.example.order_service.dto.OrderEvent;
import com.example.order_service.dto.OrderRequestDto;
import com.example.order_service.entity.Order;
import com.example.order_service.publisher.OrderPublisher;
import com.example.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderPublisher orderPublisher;


    @Transactional
    public Order createOrder(OrderRequestDto orderRequestDto){
        Order order=new Order();
        order.setProductId(orderRequestDto.getProductId());
        order.setPrice(orderRequestDto.getPrice());
        order.setOrderStatus("PENDING");

        Order savedOrder = orderRepository.save(order);

        OrderDto orderDto=new OrderDto();
        orderDto.setOrderId(savedOrder.getId());
        orderDto.setPrice(savedOrder.getPrice());
        orderDto.setProductId(savedOrder.getProductId());

        OrderEvent orderEvent=new OrderEvent("ORDER_CREATED",orderDto);
        orderPublisher.sendOrderEvent(orderEvent);

        return savedOrder;
    }
}
