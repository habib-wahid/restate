package com.example.restatestarter;


import com.example.restatestarter.config.RabbitMQConfig;
import com.example.restatestarter.request.OrderRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceClient {

    private static final Logger logger = LogManager.getLogger(OrderServiceClient.class);

    private final RabbitTemplate rabbitTemplate;

    OrderServiceClient(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // Configure RabbitMQ exchange and routing keys via application.properties
    @Value("${rabbitmq.exchange.name}")
    private String exchangeName;

    @Value("${rabbitmq.routingkey.order}")
    private String orderRoutingKey;

    @Value("${rabbitmq.routingkey.cancel}")
    private String cancelRoutingKey;

    public void order(String customerId, OrderRequest request) {

        logger.info("Order created for customer: {}", customerId);

        try {
            // Send the OrderRequest object to RabbitMQ
            rabbitTemplate.convertAndSend(RabbitMQConfig.ORDER_EXCHANGE, RabbitMQConfig.ORDER_ROUTING_KEY, request);
            logger.info("Order request published successfully for customer: {}", customerId);
        } catch (Exception e) {
            logger.error("Failed to publish order request for customer: {}. Error: {}", customerId, e.getMessage(), e);
            throw new RuntimeException("Failed to publish order request", e);
        }

    }

    public void cancel(OrderRequest request) {
        // this should implement the communication with the flight provider's APIs
        logger.info("Order cancel event published for customer:");
        rabbitTemplate.convertAndSend(RabbitMQConfig.ORDER_EXCHANGE, RabbitMQConfig.ORDER_ROUTING_KEY, request);
    }

}
