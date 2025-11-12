package com.example.restatestarter;

import com.example.restatestarter.config.RabbitMQConfig;
import com.example.restatestarter.request.OrderRequest;
import com.example.restatestarter.request.PaymentRequest;
import com.example.restatestarter.request.PaymentResult;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PaymentServiceClient {

    private static final Logger logger = LogManager.getLogger(PaymentServiceClient.class);

    private final RabbitTemplate rabbitTemplate;

    public PaymentServiceClient(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }



    public void payment(PaymentRequest request) {

        logger.info("Payment created for customer: {}", request.paymentId());

        try {
            // Send the PaymentRequest object to RabbitMQ
            rabbitTemplate.convertAndSend(RabbitMQConfig.PAYMENT_EXCHANGE, RabbitMQConfig.PAYMENT_ROUTING_KEY, request);
            logger.info("Payment request published successfully");
        } catch (Exception e) {
            logger.error("Failed to publish order request for customer: {}. Error: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to publish order request", e);
        }

    }

    public void cancel(PaymentRequest request) {
        // this should implement the communication with the flight provider's APIs
        logger.info("Order cancel event published for customer:");
        rabbitTemplate.convertAndSend(RabbitMQConfig.PAYMENT_EXCHANGE, RabbitMQConfig.PAYMENT_ROUTING_KEY, request);
    }
}
