package com.quick_pay.transaction_service.service;

import com.quick_pay.transaction_service.entity.Transaction;

import java.util.List;

public interface TransactionService {

    Transaction createTransaction(Transaction transaction);

    List<Transaction> retrieveAllTransaction();
}
