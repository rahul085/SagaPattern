package com.example.order_orchestrator.activity;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface PaymentActivities {
    @ActivityMethod
    void processPayment(Long orderId,Double amount);

    @ActivityMethod
    void refundPayment(Long orderId,Double amount);
}
