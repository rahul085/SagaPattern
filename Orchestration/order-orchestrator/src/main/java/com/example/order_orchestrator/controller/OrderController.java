package com.example.order_orchestrator.controller;

import com.example.order_orchestrator.dto.OrderRequest;
import com.example.order_orchestrator.entity.Order;
import com.example.order_orchestrator.repository.OrderRepository;
import com.example.order_orchestrator.workflow.OrderWorkflow;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final WorkflowClient workflowClient;
    private final OrderRepository orderRepository;

    @PostMapping("/create")
    public String createOrder(@RequestBody OrderRequest orderRequest){
        // 1. Create the Order entity and set it to PENDING
        Order newOrder = new Order();
        newOrder.setProductId(orderRequest.getProductId());
        newOrder.setPrice(orderRequest.getPrice());
        newOrder.setOrderStatus("PENDING");

        newOrder = orderRepository.save(newOrder);

        Long realOrderId= newOrder.getId();


        // 2. Set up the Workflow options
        WorkflowOptions workflowOptions=WorkflowOptions.newBuilder()
                .setWorkflowId("Order_Workflow "+realOrderId)
                .setTaskQueue("ORDER_TASK_QUEUE")
                .build();

        // 3. Create a stub of the workflow
        OrderWorkflow orderWorkflow = workflowClient.newWorkflowStub(OrderWorkflow.class, workflowOptions);


        //// 4. START THE SAGA ASYNCHRONOUSLY!
        WorkflowClient.start(orderWorkflow::startOrderSaga,realOrderId,orderRequest.getProductId(),orderRequest.getPrice());
        return "Order " + realOrderId + " received! Saga Orchestration started in the background.";
    }
}
