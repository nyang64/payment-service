package org.example.graphql;

import org.example.entity.Merchant;
import org.example.entity.Transaction;
import org.example.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class QueryResolver {

    @Autowired
    private PaymentService paymentService;

    @QueryMapping
    public Merchant getMerchant(@Argument Integer id) {
        return paymentService.getMerchant(id);
    }

    @QueryMapping
    public Transaction getTransaction(@Argument Integer id) {
        return paymentService.getTransaction(id);
    }

    @QueryMapping
    public List<Transaction> listTransactionsForMerchant(@Argument String merchantApiKey) {
        return paymentService.listTransactionsForMerchant(merchantApiKey);
    }
}