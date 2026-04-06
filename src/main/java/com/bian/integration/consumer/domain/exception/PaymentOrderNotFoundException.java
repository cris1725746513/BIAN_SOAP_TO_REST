package com.bian.integration.consumer.domain.exception;

import java.util.UUID;

/**
 * Excepción de dominio lanzada cuando una orden de pago no existe.
 */
public class PaymentOrderNotFoundException extends RuntimeException {

    private final UUID paymentOrderId;

    public PaymentOrderNotFoundException(UUID paymentOrderId) {
        super("Orden de pago no encontrada con id: " + paymentOrderId);
        this.paymentOrderId = paymentOrderId;
    }

    public UUID getPaymentOrderId() {
        return paymentOrderId;
    }
}
