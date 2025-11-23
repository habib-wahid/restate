package com.example.payment;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Value("${kafka.topic.payment-confirmations}")
    private String paymentConfirmationsTopic;

    @Bean
    public NewTopic orderConfirmationsTopic() {
        return TopicBuilder.name(paymentConfirmationsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
