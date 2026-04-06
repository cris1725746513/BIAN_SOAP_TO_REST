package com.bian.integration.consumer.application.command;

import com.bian.integration.consumer.domain.model.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Comando de entrada para el caso de uso InitiatePaymentOrder.
 * Transporta los datos necesarios desde el adaptador web al servicio de aplicación.
 *
 * <p>Mapeo desde SOAP {@code SubmitPaymentOrderRequest}:
 * <ul>
 *   <li>{@code externalId}             ← SOAP {@code externalId}</li>
 *   <li>{@code payerAccountId}         ← SOAP {@code debtorIban}</li>
 *   <li>{@code payeeAccountId}         ← SOAP {@code creditorIban}</li>
 *   <li>{@code paymentAmount}          ← SOAP {@code amount}</li>
 *   <li>{@code currency}               ← SOAP {@code currency}</li>
 *   <li>{@code remittanceInfo}         ← SOAP {@code remittanceInfo}</li>
 *   <li>{@code requestedExecutionDate} ← SOAP {@code requestedExecutionDate}</li>
 * </ul>
 */
public record InitiatePaymentOrderCommand(
        String externalId,
        String payerAccountId,
        String payeeAccountId,
        BigDecimal paymentAmount,
        String currency,
        PaymentType paymentType,
        String remittanceInfo,
        LocalDate requestedExecutionDate) {
}
