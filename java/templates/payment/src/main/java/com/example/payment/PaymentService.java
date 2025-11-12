package com.example.payment;

import com.example.payment.dto.PaymentRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentService {

    private List<PaymentRequest> paymentRequests = new ArrayList<>();

    public void processPayment(PaymentRequest paymentRequest) {
        System.out.println("Processing payment: " + paymentRequest);
        if (paymentRequest.isConfirmed()) {
            paymentRequests.add(paymentRequest);
            System.out.println("Payment confirmed");
        } else {
            paymentRequests.removeIf(pr -> pr.paymentId().equals(paymentRequest.paymentId()));
            System.out.println("Payment cancelled");
        }

    }
}
