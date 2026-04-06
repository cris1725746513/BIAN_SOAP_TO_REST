package com.bian.integration.consumer.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Money - Value Object")
class MoneyTest {

    @Test
    @DisplayName("Debe crear Money con valores válidos")
    void shouldCreateMoneyWithValidValues() {
        Money money = new Money(BigDecimal.valueOf(100.50), "EUR");

        assertThat(money.amount()).isEqualByComparingTo(BigDecimal.valueOf(100.50));
        assertThat(money.currency()).isEqualTo("EUR");
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el importe es nulo")
    void shouldThrowWhenAmountIsNull() {
        assertThatThrownBy(() -> new Money(null, "EUR"))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("importe");
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando la moneda es nula")
    void shouldThrowWhenCurrencyIsNull() {
        assertThatThrownBy(() -> new Money(BigDecimal.ONE, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("moneda");
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el importe es cero")
    void shouldThrowWhenAmountIsZero() {
        assertThatThrownBy(() -> new Money(BigDecimal.ZERO, "EUR"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positivo");
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el importe es negativo")
    void shouldThrowWhenAmountIsNegative() {
        assertThatThrownBy(() -> new Money(BigDecimal.valueOf(-1), "EUR"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positivo");
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando la moneda no tiene 3 caracteres")
    void shouldThrowWhenCurrencyLengthIsInvalid() {
        assertThatThrownBy(() -> new Money(BigDecimal.ONE, "EU"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("3 caracteres");
    }
}
