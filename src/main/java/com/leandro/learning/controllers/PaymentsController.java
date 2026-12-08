package com.leandro.learning.controllers;

import java.util.List;

import com.leandro.learning.entities.bd.PaymentResponse;
import com.leandro.learning.entities.bd.createpayment.CreatePaymentRequest;
import com.leandro.learning.entities.bd.createpayment.CreatePaymentResponse;
import com.leandro.learning.entities.bd.getpayment.GetPaymentResponse;
import com.leandro.learning.models.orchestrators.ManagePaymentOrchestrator;

import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

@Path("/api/v1/payments")
public class PaymentsController {

	@Inject
	ManagePaymentOrchestrator instanceManagePaymentOrchestrator;

	@POST
	public CreatePaymentResponse createPayment(CreatePaymentRequest createPaymentRequest) {
		return instanceManagePaymentOrchestrator.create(createPaymentRequest);
	}

	@GET
	@Path("/{id}")
	public GetPaymentResponse getPaymentById(@PathParam("id") Long id) {
		return instanceManagePaymentOrchestrator.getPaymentById(id);
	}
	
	@POST
	@Path("/{id}/confirm")
	public PaymentResponse confirmPayment(@PathParam("id") Long id) {
		return instanceManagePaymentOrchestrator.confirm(id);
	}
  
	@POST
	@Path("/{id}/apply")
	public PaymentResponse apply(@PathParam("id") Long id,
			@HeaderParam("X-Will-Apply-Payment") @DefaultValue("true") boolean willApplyPayment) {

		return instanceManagePaymentOrchestrator.apply(id, willApplyPayment);
	}

	@GET
	public List<PaymentResponse> getPayments() {
		return instanceManagePaymentOrchestrator.getPayments();
	}

}
