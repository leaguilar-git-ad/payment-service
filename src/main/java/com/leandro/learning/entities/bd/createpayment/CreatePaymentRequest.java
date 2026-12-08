package com.leandro.learning.entities.bd.createpayment;

public record CreatePaymentRequest(String externalReference, String accountNumber, Integer amount, String currency, String paymentMethod) {

}
