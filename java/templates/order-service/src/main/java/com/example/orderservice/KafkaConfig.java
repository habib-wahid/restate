package com.example.orderservice;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Value("${kafka.topic.order-confirmations}")
    private String orderConfirmationsTopic;

    @Bean
    public NewTopic orderConfirmationsTopic() {
        return TopicBuilder.name(orderConfirmationsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

}
