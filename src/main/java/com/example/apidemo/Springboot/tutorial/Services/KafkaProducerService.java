package com.example.apidemo.Springboot.tutorial.Services;

import com.example.apidemo.Springboot.tutorial.Config.KafkaConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public void sendProductEvent(String message) {
        kafkaTemplate.send(KafkaConfig.PRODUCT_TOPIC, message);
        System.out.println("Sent Kafka message: " + message);
    }
}
