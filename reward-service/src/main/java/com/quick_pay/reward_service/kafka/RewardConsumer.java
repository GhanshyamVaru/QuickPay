package com.quick_pay.reward_service.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.quick_pay.reward_service.entity.Reward;
import com.quick_pay.reward_service.entity.Transaction;
import com.quick_pay.reward_service.repository.RewardRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class RewardConsumer {

    private final RewardRepository rewardRepository;

    private final ObjectMapper mapper;

    public RewardConsumer(RewardRepository rewardRepository, ObjectMapper mapper) {
        this.rewardRepository = rewardRepository;
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @KafkaListener(topics = "txn-initiated", groupId = "reward-group")
    public void ConsumerTransaction(String message) throws JsonProcessingException {
        Transaction transaction = mapper.readValue(message, Transaction.class);
        try {
            if (rewardRepository.existsByTransactionId(transaction.getId())) {
                log.info("Reward already exists for transaction: " + transaction.getId());
                return;
            }
            Reward reward = new Reward();
            reward.setUserId(transaction.getSenderId());
            reward.setPoints(transaction.getAmount() * 100);
            reward.setSentAt(LocalDateTime.now());
            reward.setTransactionId(transaction.getId());

            rewardRepository.save(reward);
            log.info("Reward saved Successfully!, {}", reward);
        } catch (Exception e) {
            log.error("Failed to process transaction : {}, Error Message : {}", transaction.getId(), e.getMessage());
        }
    }
}
