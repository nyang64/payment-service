package org.example.service;

import org.example.entity.TransactionStatus;

public record ProcessPaymentResponse(Integer transactionId, TransactionStatus status, String message) {}
