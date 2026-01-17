package com.quick_pay.transaction_service.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quick_pay.transaction_service.entity.Transaction;
import com.quick_pay.transaction_service.kafka.KafkaEventProducer;
import com.quick_pay.transaction_service.repository.TransactionRepository;
import com.quick_pay.transaction_service.service.TransactionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class TransactionServiceImpl implements TransactionService {

    private final ObjectMapper objectMapper;

    private TransactionRepository transactionRepository;

    private KafkaEventProducer kafkaEventProducer;

    public TransactionServiceImpl(TransactionRepository transactionRepository, ObjectMapper objectMapper, KafkaEventProducer kafkaEventProducer) {
        this.transactionRepository = transactionRepository;
        this.objectMapper = objectMapper;
        this.kafkaEventProducer = kafkaEventProducer;
    }


    @Override
    public Transaction createTransaction(Transaction transactionRequest) {
        log.info("Enter into Method : {}", "TransactionService|createTransaction");

        Long senderId = transactionRequest.getSenderId();
        Long receiverId = transactionRequest.getReceiverId();
        Double amount = transactionRequest.getAmount();

        Transaction transaction = new Transaction(senderId, receiverId, amount, LocalDateTime.now(), "SUCCESS");
        log.info("Incoming transaction object: {}", transaction);
        Transaction saved = transactionRepository.save(transaction);
        log.info("Saved Transaction from DB: {}", saved);

        try {
            String eventPayload = objectMapper.writeValueAsString(saved);
            String key = String.valueOf(saved.getId());
            kafkaEventProducer.sendTransactionEvent(key, eventPayload);
            log.info("kafka message sent");
        } catch (Exception e) {
            log.error("Failed to send kafka event: {}", e.getMessage());
            e.printStackTrace();
        }
        return saved;
    }

    @Override
    public List<Transaction> retrieveAllTransaction() {
        return transactionRepository.findAll();
    }
}
