package com.example.payment;

import com.example.payment.dto.PaymentConfirmationRequest;
import com.example.payment.dto.PaymentRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentService {

    private List<PaymentRequest> paymentRequests = new ArrayList<>();

    private final KafkaTemplate<String, PaymentConfirmationRequest> kafkaTemplate;

    public PaymentService(KafkaTemplate<String, PaymentConfirmationRequest> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void processPayment(PaymentRequest paymentRequest) {
        System.out.println("Processing payment: " + paymentRequest);
        if (paymentRequest.isConfirmed()) {

            if (checkIfPaymentIsProcessed()){
                paymentRequests.add(paymentRequest);
                System.out.println("Payment confirmed");

                PaymentConfirmationRequest paymentConfirmationRequest = new PaymentConfirmationRequest(paymentRequest.paymentId().toString(), paymentRequest.orderAwakeId(), true);
                String paymentConfirmationTopic = "payment-confirmations";
                kafkaTemplate.send(paymentConfirmationTopic, paymentConfirmationRequest.paymentId(), paymentConfirmationRequest);

                System.out.println("Payment confirmation sent to topic: " + paymentConfirmationTopic);
            } else {

                PaymentConfirmationRequest paymentConfirmationRequest = new PaymentConfirmationRequest(paymentRequest.paymentId().toString(), paymentRequest.orderAwakeId(), false);
                String paymentConfirmationTopic = "payment-confirmations";
                kafkaTemplate.send(paymentConfirmationTopic, paymentConfirmationRequest.paymentId(), paymentConfirmationRequest);

                System.out.println("Payment confirmation sent to topic: " + paymentConfirmationTopic);
            }


        } else {

            paymentRequests.removeIf(pr -> pr.paymentId().equals(paymentRequest.paymentId()));

            System.out.println("Payment cancelled");
        }

    }

    private boolean checkIfPaymentIsProcessed() {
        System.out.println("Processing payment requests:");
        return paymentRequests.size() % 3 != 2;
    }
}

