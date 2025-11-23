package com.example.orderservice;

import com.example.orderservice.dto.OrderConfirmationRequest;
import com.example.orderservice.dto.OrderRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private List<OrderRequest> orders = new ArrayList<>();

    @Value("${kafka.topic.order-confirmations}")
    private String orderConfirmationsTopic;

    private final KafkaTemplate<String, OrderConfirmationRequest> kafkaTemplate;

    public OrderService(KafkaTemplate<String, OrderConfirmationRequest> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void addOrder(OrderRequest orderRequest) {
        if (orderRequest.isConfirmed()) {

            if (checkIfOrderIsProcessed()) {
                orders.add(orderRequest);
                System.out.println("Order added: " + orderRequest + "& Order size: " + orders.size());


                OrderConfirmationRequest orderConfirmationRequest = new OrderConfirmationRequest(orderRequest.orderId(), orderRequest.orderAwakeId(), true);
                kafkaTemplate.send(orderConfirmationsTopic, String.valueOf(orderRequest.orderId()), orderConfirmationRequest);

            } else {
                OrderConfirmationRequest orderConfirmationRequest = new OrderConfirmationRequest(orderRequest.orderId(), orderRequest.orderAwakeId(), false);
                kafkaTemplate.send(orderConfirmationsTopic, String.valueOf(orderRequest.orderId()), orderConfirmationRequest);
            }
        } else {
            orders.removeLast();
            System.out.println("Order removed: " + orderRequest + "& Order size: " + orders.size());
        }

    }

    private boolean checkIfOrderIsProcessed() {
        System.out.println("Processing order");
        return true;
    }
}
