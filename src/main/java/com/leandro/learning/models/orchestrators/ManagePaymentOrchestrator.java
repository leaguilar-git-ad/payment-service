package com.leandro.learning.models.orchestrators;

import java.util.List;

import com.leandro.learning.entities.bd.PaymentResponse;
import com.leandro.learning.entities.bd.createpayment.CreatePaymentRequest;
import com.leandro.learning.entities.bd.createpayment.CreatePaymentResponse;
import com.leandro.learning.entities.bd.getpayment.GetPaymentRequest;
import com.leandro.learning.entities.bd.getpayment.GetPaymentResponse;
import com.leandro.learning.models.db.createpayment.FCreatePayment;
import com.leandro.learning.models.db.getpayment.FGetPayment;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class ManagePaymentOrchestrator {
	
	@Inject
	FCreatePayment instanceFCreatePayment;
	
	@Inject
	FGetPayment instanceFGetPayment;

	public PaymentResponse apply(Long id, boolean willApplyPayment) {
		// TODO Auto-generated method stub
		return null;
	}

	public PaymentResponse confirm(Long id) {
		// TODO Auto-generated method stub
		return null;
	}

	public CreatePaymentResponse create(CreatePaymentRequest createPaymentRequest) {
		
		return instanceFCreatePayment.createPayment(createPaymentRequest);
	}

	public GetPaymentResponse getPaymentById(Long id) {
		
		GetPaymentRequest getPaymentRequest = new GetPaymentRequest(id); 
		
		return instanceFGetPayment.getTransaction(getPaymentRequest); 
	}

	public List<PaymentResponse> getPayments() {
		// TODO Auto-generated method stub
		return null;
	}

}
