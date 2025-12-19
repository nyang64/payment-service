package org.example.input;

import org.example.entity.Currency;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentInput {
    private String merchantApiKey;
    private BigDecimal amount;
    private Currency currency = Currency.USD;
    private String cardNumber;
    private String cardExpiry;
    private String cvv;
}