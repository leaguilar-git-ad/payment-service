package com.leandro.learning.entities.bd.createpayment;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CreatePaymentResponse(@JsonProperty("id_transaction") Long idTransaction,
		@JsonProperty("external_reference") String externalReference,
		@JsonProperty("account_number") String accountNumber, BigDecimal amount, String currency,
		@JsonProperty("payment_method") String paymentMethod, String status,
		@JsonProperty("created_at") OffsetDateTime createdAt, @JsonProperty("updated_at") OffsetDateTime updatedAt) {
}