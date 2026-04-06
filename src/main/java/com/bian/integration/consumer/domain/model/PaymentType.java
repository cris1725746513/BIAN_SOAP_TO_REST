package com.bian.integration.consumer.domain.model;

/**
 * Tipo de instrucción de pago - alineado con taxonomía BIAN.
 */
public enum PaymentType {
    CREDIT_TRANSFER,
    DIRECT_DEBIT,
    INSTANT_PAYMENT,
    INTERNAL_TRANSFER
}
