package com.quick_pay.notification_service.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.quick_pay.notification_service.entity.Notification;
import com.quick_pay.notification_service.entity.Transaction;
import com.quick_pay.notification_service.repository.NotificationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class NotificationConsumer {

    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper;

    public NotificationConsumer(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @KafkaListener(topics = "txn-initiated", groupId = "notification-group")
    public void consumeTransaction(String message) throws JsonProcessingException {
        Transaction transaction = objectMapper.readValue(message, Transaction.class);
        Notification notification = new Notification();
        notification.setUserId(transaction.getSenderId().toString());
        String notify = "$ " + transaction.getAmount() + " receive from " + transaction.getSenderId() + " to " + transaction.getReceiverId();
        notification.setMessage(notify);
        notification.setSendAt(LocalDateTime.now());
        notificationRepository.save(notification);
        log.info(notify);
    }
}
