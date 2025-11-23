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
import dev.restate.sdk.common.TerminalException;
import dev.restate.sdk.springboot.RestateService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@RestateService
public class SagaOrchestrator {

    //todo : restate production deployment, how to use external db, can we use rabbitmq with xstate

    private final OrderServiceClient orderServiceClient;
    private final PaymentServiceClient paymentServiceClient;

    public SagaOrchestrator(OrderServiceClient orderServiceClient, PaymentServiceClient paymentServiceClient) {
        this.orderServiceClient = orderServiceClient;
        this.paymentServiceClient = paymentServiceClient;
    }

    @Handler
    public void startOrderProcessingSaga(Context ctx, OrderDetails request) {

        List<Runnable> compensations = new ArrayList<>();

        try {
            String currentContextId = ctx.random().nextUUID().toString();

            System.out.println("Current context id: " + currentContextId);

            var orderConfirmation = ctx.awakeable(OrderResult.class);

            var orderRequest = new OrderRequest(UUID.randomUUID(), request.customerName(), orderConfirmation.id(), true);
            var orderCancelRequest = new OrderRequest(UUID.randomUUID(), request.customerName(), orderConfirmation.id(), false);

            compensations.add(() -> ctx.run("Cancel Order", () -> orderServiceClient.cancel(orderCancelRequest)));

            ctx.run("Place Order", () -> orderServiceClient.order(request.customerName(), orderRequest));

            OrderResult result = orderConfirmation.await();

           if (!result.isConfirmed()) {
               Collections.reverse(compensations);

               for (Runnable compensation : compensations) {
                   compensation.run();
               }

               throw new TerminalException("Order not confirmed");
           }


            System.out.println("Order confirmed with result: " + result.orderId());

            System.out.println("Payment flow started");


            var paymentConfirmation = ctx.awakeable(PaymentResult.class);

            var paymentRequest = new PaymentRequest(UUID.randomUUID(), request.totalPrice(), paymentConfirmation.id(), true);
            var paymentCancelRequest = new PaymentRequest(UUID.randomUUID(), request.totalPrice(), paymentConfirmation.id(), false);

            compensations.add(() -> ctx.run("Cancel Payment", () -> paymentServiceClient.cancel(paymentCancelRequest)));

            ctx.run("Start payment", () -> paymentServiceClient.payment(paymentRequest));

            PaymentResult paymentResult = paymentConfirmation.await();

            if (!paymentResult.isConfirmed()) {
                Collections.reverse(compensations);

                for (Runnable compensation : compensations) {
                    compensation.run();
                }

                throw new TerminalException("Payment not confirmed");
            }


        } catch (TerminalException e) {
            System.out.println("Error: " + e.getMessage());
        }


    }

    @Handler
    public void orderConfirm(Context ctx, OrderConfirmationRequest orderConfirmationRequest) {
        System.out.println("Order confirmed with result: " + orderConfirmationRequest.toString());
        OrderResult result = new OrderResult(orderConfirmationRequest.orderId().toString(), 1200.00, orderConfirmationRequest.isConfirmed());
        ctx.awakeableHandle(orderConfirmationRequest.orderAwakeId()).resolve(OrderResult.class, result);
    }

    @Handler
    public void paymentConfirm(Context ctx, PaymentConfirmationRequest paymentConfirmationRequest) {
        // Resolve the awakeable to continue the payment flow
        System.out.println("Payment confirmed with result: " + paymentConfirmationRequest.toString());
        PaymentResult result = new PaymentResult(paymentConfirmationRequest.paymentId(), 1200.00, paymentConfirmationRequest.isConfirmed());
        ctx.awakeableHandle(paymentConfirmationRequest.orderAwakeId()).resolve(PaymentResult.class, result);
    }
}
