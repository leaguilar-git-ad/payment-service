package com.leandro.learning.models.db.updatepayment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.sql.DataSource;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import com.leandro.learning.common.Utils;
import com.leandro.learning.entities.bd.updatepayment.UpdatePaymentRequest;
import com.leandro.learning.entities.bd.updatepayment.UpdatePaymentResponse;

import jakarta.enterprise.context.ApplicationScoped;
import tools.jackson.databind.ObjectMapper;

@ApplicationScoped
public class FUpdatePayment {

	private static final Logger logger = Logger.getLogger(FUpdatePayment.class);

	private final DataSource dataSource;
	private final ObjectMapper objectMapper;

	private final String functionSql;

	public FUpdatePayment(@ConfigProperty(name = "payment.db.function.update") String functionSql,
			DataSource dataSource, ObjectMapper objectMapper) {
		this.functionSql = functionSql;
		this.dataSource = dataSource;
		this.objectMapper = objectMapper;

	}

	public UpdatePaymentResponse updatePayment(UpdatePaymentRequest updatePaymentRequest) {
		logger.debugf("Method: {}", Utils.getNameMethod());
		try {
			String jsonPayload = objectMapper.writeValueAsString(updatePaymentRequest);
			logger.debugf("Request a enviar: %s", jsonPayload);

			try (Connection conn = dataSource.getConnection();
					PreparedStatement ps = conn.prepareStatement(functionSql)) {

				ps.setString(1, jsonPayload);

				try (ResultSet rs = ps.executeQuery()) {
					if (!rs.next()) {
						return null;
					}

					String responseJson = rs.getString(1);
					logger.debugf("Respuesta de f_create_transaction: %s", responseJson);

					if (responseJson == null || responseJson.isBlank()) {
						return null;
					}

					return objectMapper.readValue(responseJson, UpdatePaymentResponse.class);
				}
			}
		} catch (Exception e) {
			logger.errorf(e, "Error ejecutando payment.f_create_transaction");
			throw new RuntimeException("Error ejecutando f_create_transaction en BD", e);
		}
	}
}
