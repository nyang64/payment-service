package org.example.service;

import org.example.entity.Merchant;
import org.example.entity.Transaction;
import org.example.entity.TransactionStatus;
import org.example.input.PaymentInput;
import org.example.repository.MerchantRepository;
import org.example.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentService {

    @Autowired
    private MerchantRepository merchantRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    public Merchant getMerchant(Integer id) {
        return merchantRepository.findById(id).orElseThrow(() -> new RuntimeException("Merchant not found"));
    }

    public Transaction getTransaction(Integer id) {
        return transactionRepository.findById(id).orElseThrow(() -> new RuntimeException("Transaction not found"));
    }

    public List<Transaction> listTransactionsForMerchant(String apiKey) {
        Merchant merchant = merchantRepository.findByApiKey(apiKey)
            .orElseThrow(() -> new RuntimeException("Invalid API key"));
        return transactionRepository.findByMerchantId(merchant.getId());
    }

    public ProcessPaymentResponse processPayment(PaymentInput input) {
        // Authenticate merchant
        Merchant merchant = merchantRepository.findByApiKey(input.getMerchantApiKey())
            .orElseThrow(() -> new RuntimeException("Invalid API key"));

        // Simulate card validation (in real: call payment gateway)
        if (input.getCardNumber().length() != 16 || input.getCvv().length() != 3) {
            throw new RuntimeException("Invalid card details");
        }
        // Extract last 4 digits
        String cardLast4 = input.getCardNumber().substring(12);

        // Create transaction
        Transaction transaction = new Transaction();
        transaction.setMerchantId(merchant.getId());
        transaction.setAmount(input.getAmount());
        transaction.setCurrency(input.getCurrency());
        transaction.setCardLast4(cardLast4);

        // Simulate processing: 80% success rate for demo
        if (Math.random() > 0.2) {
            transaction.setStatus(TransactionStatus.SUCCESS);
            transaction.setResponseMessage("Payment successful");
        } else {
            transaction.setStatus(TransactionStatus.FAILED);
            transaction.setResponseMessage("Payment failed: Insufficient funds");
        }

        transaction = transactionRepository.save(transaction);

        return new ProcessPaymentResponse(transaction.getId(), transaction.getStatus(), transaction.getResponseMessage());
    }
}

// Simple response DTO
//record ProcessPaymentResponse(Integer transactionId, TransactionStatus status, String message) {}