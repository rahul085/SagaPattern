package com.example.payment_service.activity;

import com.example.payment_service.entity.Payment;
import com.example.payment_service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentActivitiesImpl implements PaymentActivities{
    private final PaymentRepository paymentRepository;
    @Override
    public void processPayment(Long orderId, Double amount) {
        System.out.println("Processing payment of rupees "+amount+" for orderId: "+orderId);
        if(amount>1000.00){
            throw new RuntimeException("Insufficient Funds: Amount exceeds limits");
        }
        Payment payment=new Payment();
        payment.setOrderId(orderId);
        payment.setAmount(amount);
        payment.setStatus("SUCCESSFUL");
        paymentRepository.save(payment);

        System.out.println("Payment successful...");

    }

    @Override
    public void refundPayment(Long orderId, Double amount) {

        System.out.println("Compensating Transaction: Refunding amount of "+amount+" rupees for the orderId: "+orderId);
        Payment payment = paymentRepository.findById(orderId).orElseThrow(() -> new RuntimeException("No order found"));
        payment.setStatus("FAILED");
        paymentRepository.save(payment);

    }
}
