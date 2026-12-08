package com.leandro.learning.models.db.getpayment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.sql.DataSource;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import com.leandro.learning.common.Utils;
import com.leandro.learning.entities.bd.getpayment.GetPaymentRequest;
import com.leandro.learning.entities.bd.getpayment.GetPaymentResponse;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import tools.jackson.databind.ObjectMapper;

@ApplicationScoped
public class FGetPayment {

	private static final Logger logger = Logger.getLogger(FGetPayment.class);

	private final DataSource dataSource;
	private final ObjectMapper objectMapper;
	private final String functionSql;

	@Inject
	public FGetPayment(@ConfigProperty(name = "payment.db.function.get") String functionSql, DataSource dataSource,
			ObjectMapper objectMapper) {
		this.functionSql = functionSql;
		this.dataSource = dataSource;
		this.objectMapper = objectMapper;
	}

	public GetPaymentResponse getTransaction(GetPaymentRequest getPaymentRequest) {
		logger.debugf("Method: {}", Utils.getNameMethod());

		try {
			String jsonPayload = objectMapper.writeValueAsString(getPaymentRequest);
			logger.debugf("Request a enviar: %s", jsonPayload);

			try (Connection conn = dataSource.getConnection();
					PreparedStatement ps = conn.prepareStatement(functionSql)) {

				ps.setString(1, jsonPayload);

				try (ResultSet rs = ps.executeQuery()) {
					if (!rs.next()) {
						return null;
					}

					String responseJson = rs.getString(1);
					logger.debugf("Respuesta de f_get_transaction: %s", responseJson);

					if (responseJson == null || responseJson.isBlank()) {
						return null;
					}

					return objectMapper.readValue(responseJson, GetPaymentResponse.class);
				}
			}
		} catch (Exception e) {
			logger.errorf(e, "Error ejecutando payment.f_get_transaction");
			throw new RuntimeException("Error ejecutando f_get_transaction en BD", e);
		}

	}

}
