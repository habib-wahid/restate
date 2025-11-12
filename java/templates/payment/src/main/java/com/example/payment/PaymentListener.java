package com.example.payment;

import com.example.payment.dto.PaymentRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentListener {

    private final ObjectMapper objectMapper;
    private final PaymentService paymentService;

    public PaymentListener(ObjectMapper objectMapper, PaymentService paymentService) {
        this.objectMapper = objectMapper;
        this.paymentService = paymentService;
    }

    @RabbitListener(queues = "payment.queue")
    public void receiveOrderRequest(String payment) throws JsonProcessingException {
        System.out.println("📩 Received message: " + payment);
        PaymentRequest paymentRequest = objectMapper.readValue(payment, PaymentRequest.class);
        paymentService.processPayment(paymentRequest);
    }

}
