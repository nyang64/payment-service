package org.example.graphql;

import org.example.input.PaymentInput;
import org.example.service.PaymentService;
import org.example.service.ProcessPaymentResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;

@Controller
public class MutationResolver {

    @Autowired
    private PaymentService paymentService;

    @MutationMapping
    public ProcessPaymentResponse processPayment(@Argument PaymentInput input) {
        return paymentService.processPayment(input);
    }
}