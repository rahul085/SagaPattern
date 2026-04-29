package com.example.order_orchestrator.workflow;

import com.example.order_orchestrator.activity.InventoryActivities;
import com.example.order_orchestrator.activity.OrderActivities;
import com.example.order_orchestrator.activity.PaymentActivities;
import io.temporal.activity.ActivityOptions;

import io.temporal.failure.ActivityFailure;
import io.temporal.common.RetryOptions;
import io.temporal.workflow.Saga;
import io.temporal.workflow.Workflow;

import java.time.Duration;

public class OrderWorkflowImpl implements OrderWorkflow{

    // 1.Defining the rules for our workers
    private final ActivityOptions paymentOptions=ActivityOptions.newBuilder()
            .setStartToCloseTimeout(Duration.ofMinutes(1))
            .setTaskQueue("PAYMENT_TASK_QUEUE")// How long a worker has to finish the task
            .setRetryOptions(RetryOptions.newBuilder()
                    .setMaximumAttempts(3) // If a worker crashes, Temporal will retry 3 times automatically
                    .build())
            .build();

    private final ActivityOptions inventoryOptions=ActivityOptions.newBuilder()
            .setStartToCloseTimeout(Duration.ofMinutes(1))
            .setTaskQueue("INVENTORY_TASK_QUEUE")// How long a worker has to finish the task
            .setRetryOptions(RetryOptions.newBuilder()
                    .setMaximumAttempts(3) // If a worker crashes, Temporal will retry 3 times automatically
                    .build())
            .build();

    private final ActivityOptions orderOptions=ActivityOptions.newBuilder()
            .setStartToCloseTimeout(Duration.ofMinutes(1))
            .setTaskQueue("ORDER_TASK_QUEUE")// How long a worker has to finish the task
            .setRetryOptions(RetryOptions.newBuilder()
                    .setMaximumAttempts(3) // If a worker crashes, Temporal will retry 3 times automatically
                    .build())
            .build();

    // 2. Create the stubs (These are remote controllers that talk to temporal server)
    private final PaymentActivities paymentActivities=Workflow.newActivityStub(PaymentActivities.class, paymentOptions);
    private final InventoryActivities inventoryActivities=Workflow.newActivityStub(InventoryActivities.class,inventoryOptions);
    private final OrderActivities orderActivities=Workflow.newActivityStub(OrderActivities.class,orderOptions);


    @Override
    public void startOrderSaga(Long orderId, Integer productId, Double price) {
        // 3. Initialize the Saga pattern. setParallelCompensation(false) ensures rollbacks run in exact reverse order.
        Saga saga=new Saga(new Saga.Options.Builder().setParallelCompensation(false).build());

        try{
            // Forward execution
            System.out.println("Step 1: Commanding payment service...");
            paymentActivities.processPayment(orderId,price);

            // Immediately register rollback action. Temporal remembers this in its event history.
            saga.addCompensation(paymentActivities::refundPayment,orderId,price);

            System.out.println("Step 2: Commanding inventory service ... ");
            inventoryActivities.deductInventory(orderId,productId);

            saga.addCompensation(inventoryActivities::restoreInventory,orderId,productId);

            System.out.println("Step 3: Commanding order service to complete...");
            orderActivities.updateOrderStatus(orderId,"COMPLETED");


        } catch (ActivityFailure e){
            System.err.println("Saga Failed! Triggering Compensating transactions for Order: "+orderId);
            // This single command tells Temporal to fire every registered compensation in reverse order.
            saga.compensate();

            // Mark the final state as Failed
            orderActivities.updateOrderStatus(orderId,"Failed");

            throw e;
        }

    }
}
