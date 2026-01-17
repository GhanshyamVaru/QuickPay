package com.quick_pay.transaction_service.dto;

import lombok.Data;

@Data
public class TransferRequest {

    private String senderName;

    private String receiverName;

    private Double amount;

    public TransferRequest(){

    }

    public TransferRequest(String senderName, String receiverName, Double amount) {
        this.senderName = senderName;
        this.receiverName = receiverName;
        this.amount = amount;
    }
}
