package com.bian.integration.consumer.domain.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Aggregate Root del dominio Payment Initiation.
 * Encapsula la lógica de negocio de una orden de pago BIAN (BQ: PaymentOrder).
 *
 * <p>Mapeo desde legacy SOAP (PaymentOrderService.wsdl):
 * <ul>
 *   <li>{@code externalId}            ← SOAP {@code externalId}</li>
 *   <li>{@code payerAccountId}        ← SOAP {@code debtorIban}</li>
 *   <li>{@code payeeAccountId}        ← SOAP {@code creditorIban}</li>
 *   <li>{@code amount.amount}         ← SOAP {@code amount}</li>
 *   <li>{@code amount.currency}       ← SOAP {@code currency}</li>
 *   <li>{@code remittanceInfo}        ← SOAP {@code remittanceInfo}</li>
 *   <li>{@code requestedExecutionDate}← SOAP {@code requestedExecutionDate}</li>
 * </ul>
 */
public class PaymentOrder {

    private final UUID id;
    private final String externalId;
    private final String payerAccountId;
    private final String payeeAccountId;
    private final Money amount;
    private final PaymentType paymentType;
    private final String remittanceInfo;
    private final LocalDate requestedExecutionDate;
    private PaymentOrderStatus status;
    private final OffsetDateTime initiatedDate;
    private OffsetDateTime lastUpdatedDate;

    private PaymentOrder(
            UUID id,
            String externalId,
            String payerAccountId,
            String payeeAccountId,
            Money amount,
            PaymentType paymentType,
            String remittanceInfo,
            LocalDate requestedExecutionDate,
            PaymentOrderStatus status,
            OffsetDateTime initiatedDate,
            OffsetDateTime lastUpdatedDate) {
        this.id = Objects.requireNonNull(id, "id no puede ser nulo");
        this.externalId = externalId;
        this.payerAccountId = Objects.requireNonNull(payerAccountId, "payerAccountId no puede ser nulo");
        this.payeeAccountId = Objects.requireNonNull(payeeAccountId, "payeeAccountId no puede ser nulo");
        this.amount = Objects.requireNonNull(amount, "amount no puede ser nulo");
        this.paymentType = Objects.requireNonNull(paymentType, "paymentType no puede ser nulo");
        this.remittanceInfo = remittanceInfo;
        this.requestedExecutionDate = Objects.requireNonNull(
                requestedExecutionDate, "requestedExecutionDate no puede ser nulo");
        this.status = Objects.requireNonNull(status, "status no puede ser nulo");
        this.initiatedDate = Objects.requireNonNull(initiatedDate, "initiatedDate no puede ser nulo");
        this.lastUpdatedDate = Objects.requireNonNull(lastUpdatedDate, "lastUpdatedDate no puede ser nulo");
    }

    /**
     * Factory method: inicia una nueva orden de pago con estado INITIATED.
     * Representa la operación BIAN "Initiate" sobre el BQ PaymentOrder.
     * Equivale a la operación SOAP {@code SubmitPaymentOrder}.
     */
    public static PaymentOrder initiate(
            String externalId,
            String payerAccountId,
            String payeeAccountId,
            Money amount,
            PaymentType paymentType,
            String remittanceInfo,
            LocalDate requestedExecutionDate) {
        OffsetDateTime now = OffsetDateTime.now();
        return new PaymentOrder(
                UUID.randomUUID(),
                externalId,
                payerAccountId,
                payeeAccountId,
                amount,
                paymentType,
                remittanceInfo,
                requestedExecutionDate,
                PaymentOrderStatus.INITIATED,
                now,
                now);
    }

    /**
     * Factory method para reconstruir desde persistencia.
     */
    public static PaymentOrder reconstitute(
            UUID id,
            String externalId,
            String payerAccountId,
            String payeeAccountId,
            Money amount,
            PaymentType paymentType,
            String remittanceInfo,
            LocalDate requestedExecutionDate,
            PaymentOrderStatus status,
            OffsetDateTime initiatedDate,
            OffsetDateTime lastUpdatedDate) {
        return new PaymentOrder(
                id, externalId, payerAccountId, payeeAccountId, amount,
                paymentType, remittanceInfo, requestedExecutionDate,
                status, initiatedDate, lastUpdatedDate);
    }

    public UUID getId() {
        return id;
    }

    public String getExternalId() {
        return externalId;
    }

    public String getPayerAccountId() {
        return payerAccountId;
    }

    public String getPayeeAccountId() {
        return payeeAccountId;
    }

    public Money getAmount() {
        return amount;
    }

    public PaymentType getPaymentType() {
        return paymentType;
    }

    public String getRemittanceInfo() {
        return remittanceInfo;
    }

    public LocalDate getRequestedExecutionDate() {
        return requestedExecutionDate;
    }

    public PaymentOrderStatus getStatus() {
        return status;
    }

    public OffsetDateTime getInitiatedDate() {
        return initiatedDate;
    }

    public OffsetDateTime getLastUpdatedDate() {
        return lastUpdatedDate;
    }
}
