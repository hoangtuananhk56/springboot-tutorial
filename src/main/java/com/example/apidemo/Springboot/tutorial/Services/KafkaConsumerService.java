package com.example.apidemo.Springboot.tutorial.Services;

import com.example.apidemo.Springboot.tutorial.Config.KafkaConfig;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    @KafkaListener(topics = KafkaConfig.PRODUCT_TOPIC, groupId = "springboot-tutorial-group")
    public void consumeProductEvent(String message) {
        System.out.println("Received Kafka message: " + message);
        // Add your business logic here (e.g., send notifications, update analytics, etc.)
    }
}
