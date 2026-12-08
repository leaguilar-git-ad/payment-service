package com.leandro.learning.entities.httpclients.bank;

import java.math.BigDecimal;

public record BankPaymentResponse(

		String reference, String bankReference, String statusCode, BigDecimal amount, String currency, String message

) {
}