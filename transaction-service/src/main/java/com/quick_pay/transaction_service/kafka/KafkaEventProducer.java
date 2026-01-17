package com.quick_pay.transaction_service.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.quick_pay.transaction_service.entity.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
public class KafkaEventProducer {

    private static final String TOPIC = "txn-initiated";

    private final KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper;

    @Autowired
    public KafkaEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        // Register  Module to Handle Java 8 date/time serialization
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    //Send raw String Message
    public void sendTransactionEvent(String key, String message) {
        log.info("Sending to kafka topic: {}, key: {}, message:{}", TOPIC, key, message);
        CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(TOPIC, key, message);

        future.thenAccept(result -> {

            RecordMetadata metadata = result.getRecordMetadata();
            log.info("Kafka Message Sent Successfully! Topic:{} , Partition:{}", metadata.topic(), metadata.partition());
        }).exceptionally(ex -> {
            log.error("Failed to send Kafka Message :{}", ex.getMessage());
            return null;
        });
    }

    //send Transaction Object serialized as JSON String
    public void sendTransactionEvent(String key, Transaction transaction) {
        try {
            String message = objectMapper.writeValueAsString(transaction);
            sendTransactionEvent(key, message);
        } catch (JsonProcessingException e) {
            log.error("Error Serializing transaction: {}", e.getMessage());
        }
    }
}

