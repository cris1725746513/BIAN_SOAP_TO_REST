package com.bian.integration.consumer.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value Object que representa un importe monetario.
 * Inmutable y autovalidado en construcción.
 */
public record Money(BigDecimal amount, String currency) {

    public Money {
        Objects.requireNonNull(amount, "El importe no puede ser nulo");
        Objects.requireNonNull(currency, "La moneda no puede ser nula");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El importe debe ser positivo, recibido: " + amount);
        }
        if (currency.length() != 3) {
            throw new IllegalArgumentException(
                    "La moneda debe ser un código ISO 4217 de 3 caracteres, recibido: " + currency);
        }
    }
}
