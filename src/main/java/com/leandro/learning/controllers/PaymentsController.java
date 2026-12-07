package com.leandro.learning.controllers;

import java.util.List;

import com.leandro.learning.entities.bd.PaymentResponse;
import com.leandro.learning.models.orchestrators.ManagePaymentOrchestrator;

import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/v1/payments")
public class PaymentsController {

	@Inject
	ManagePaymentOrchestrator instanceManagePaymentOrchestrator;

	@POST
	@Produces(MediaType.TEXT_PLAIN)
	public PaymentResponse createPayment() {
		return instanceManagePaymentOrchestrator.create();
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
	@Path("/{id}")
	public PaymentResponse getPaymentById(@PathParam("id") Long id) {
		return instanceManagePaymentOrchestrator.getPaymentById(id);
	}

	@GET
	public List<PaymentResponse> getPayments() {
		return instanceManagePaymentOrchestrator.getPayments();
	}

}
