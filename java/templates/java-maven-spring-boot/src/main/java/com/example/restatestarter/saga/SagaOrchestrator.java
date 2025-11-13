package com.example.restatestarter.saga;

import com.example.restatestarter.OrderServiceClient;
import com.example.restatestarter.PaymentServiceClient;
import com.example.restatestarter.request.OrderConfirmationRequest;
import com.example.restatestarter.request.OrderDetails;
import com.example.restatestarter.request.OrderRequest;
import com.example.restatestarter.request.OrderResult;
import com.example.restatestarter.request.PaymentConfirmationRequest;
import com.example.restatestarter.request.PaymentRequest;
import com.example.restatestarter.request.PaymentResult;
import dev.restate.sdk.Context;
import dev.restate.sdk.annotation.Handler;
import dev.restate.sdk.springboot.RestateService;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RestateService
public class SagaOrchestrator {

    private final OrderServiceClient orderServiceClient;
    private final PaymentServiceClient paymentServiceClient;

    public SagaOrchestrator(OrderServiceClient orderServiceClient, PaymentServiceClient paymentServiceClient) {
        this.orderServiceClient = orderServiceClient;
        this.paymentServiceClient = paymentServiceClient;
    }

    @Handler
    public void startOrderProcessingSaga(Context ctx, OrderDetails request) {

        boolean isOrderCreated = false;
        boolean isPaymentProcessed = false;

        try {
            String currentContextId = ctx.random().nextUUID().toString();

            System.out.println("Current context id: " + currentContextId);

            var orderConfirmation = ctx.awakeable(OrderResult.class);

            var orderRequest = new OrderRequest(UUID.randomUUID(), request.customerName(), orderConfirmation.id(), true);

            isOrderCreated = true;

            ctx.run("Place Order", () -> orderServiceClient.order(request.customerName(), orderRequest));

            OrderResult result = orderConfirmation.await(Duration.ofSeconds(60));

            System.out.println("Order confirmed with result: " + result.orderId());

            System.out.println("Payment flow started");


            var paymentConfirmation = ctx.awakeable(PaymentResult.class);

            var paymentRequest = new PaymentRequest(UUID.randomUUID(), request.totalPrice(), paymentConfirmation.id(), true);

            isPaymentProcessed = true;

            ctx.run("Start payment", () -> paymentServiceClient.payment(paymentRequest));

            PaymentResult paymentResult = paymentConfirmation.await(Duration.ofSeconds(60));

            System.out.println("Payment confirmed with result: " + paymentResult.paymentId());



        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());

            if (isOrderCreated) {
                var cancelOrderRequest = new OrderRequest(UUID.randomUUID(), request.customerName(),"Awake-Id", false);
                ctx.run("Cancel Order", () -> orderServiceClient.cancel(cancelOrderRequest));
            }

            System.out.println("Order flow cancelled");

            if (isPaymentProcessed) {
                var reversePayment = new PaymentRequest(UUID.randomUUID(), request.totalPrice(), "Awake-Id", false);
                ctx.run("Cancle payment ", () -> paymentServiceClient.cancel(reversePayment));
            }

            System.out.println("Payment flow cancelled");
        }


    }

    @Handler
    public void orderConfirm(Context ctx, OrderConfirmationRequest orderConfirmationRequest) {
        // Resolve the awakeable to continue the payment flow

        System.out.println("Order confirmed with result: " + orderConfirmationRequest.toString());
        OrderResult result = new OrderResult(orderConfirmationRequest.orderId().toString(), 1200.00);
        ctx.awakeableHandle(orderConfirmationRequest.orderAwakeId()).resolve(OrderResult.class, result);
    }

    @Handler
    public void paymentConfirm(Context ctx, PaymentConfirmationRequest paymentConfirmationRequest) {
        // Resolve the awakeable to continue the payment flow

        PaymentResult result = new PaymentResult(paymentConfirmationRequest.paymentId(), 1200.00);
        ctx.awakeableHandle(paymentConfirmationRequest.orderAwakeId()).resolve(PaymentResult.class, result);
    }
}
