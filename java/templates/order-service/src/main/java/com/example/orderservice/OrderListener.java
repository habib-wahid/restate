package com.example.orderservice;

import com.example.orderservice.dto.OrderRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderListener {

    private final ObjectMapper objectMapper;
    private final OrderService orderService;

    public OrderListener(ObjectMapper objectMapper, OrderService orderService) {
        this.objectMapper = objectMapper;
        this.orderService = orderService;
    }

    @RabbitListener(queues = "order.queue")
    public void receiveOrderRequest(String orderMessage) throws JsonProcessingException {
        System.out.println("📩 Received message: " + orderMessage);
        OrderRequest orderRequest = objectMapper.readValue(orderMessage, OrderRequest.class);
        orderService.addOrder(orderRequest);
    }

}
