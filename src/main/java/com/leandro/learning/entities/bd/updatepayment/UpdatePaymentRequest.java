package com.leandro.learning.entities.bd.updatepayment;

import java.util.List;

public record UpdatePaymentRequest(Long idTransaction, String status, List<TransactionDetails> detail) {

}
