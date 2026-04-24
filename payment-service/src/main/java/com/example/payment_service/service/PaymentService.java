package com.example.payment_service.service;

import com.example.payment_service.dto.OrderDto;
import com.example.payment_service.dto.OrderEvent;
import com.example.payment_service.dto.PaymentDto;
import com.example.payment_service.dto.PaymentEvent;
import com.example.payment_service.entity.Payment;
import com.example.payment_service.publisher.PaymentPublisher;
import com.example.payment_service.repository.PaymentRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final PaymentPublisher paymentPublisher;

    @Transactional
    public void processPayments(OrderEvent orderEvent){
        OrderDto orderDto = orderEvent.getOrderDto();

        Payment payment=new Payment();
        payment.setOrderId(orderDto.getOrderId());
        payment.setAmount(orderDto.getPrice());


        boolean isPaymentSuccessful=orderDto.getPrice()<=1000;

        if(isPaymentSuccessful){
            payment.setStatus("SUCCESS");
        }
        else{
            payment.setStatus("FAILED");
        }

        paymentRepository.save(payment);

        PaymentDto paymentDto=new PaymentDto(orderDto.getOrderId(),orderDto.getPrice(),orderDto.getProductId());
        String eventType=isPaymentSuccessful?"PAYMENT_SUCCESSFUL":"PAYMENT_FAILED";

        PaymentEvent paymentEvent=new PaymentEvent(eventType,paymentDto);
        paymentPublisher.sendPaymentEvent(paymentEvent);



    }

}
