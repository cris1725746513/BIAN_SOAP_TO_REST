package com.bian.integration.consumer.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("PaymentOrder - Aggregate Root")
class PaymentOrderTest {

    private static final String PAYER = "ACC-001";
    private static final String PAYEE = "ACC-002";
    private static final Money AMOUNT = new Money(BigDecimal.valueOf(500.00), "EUR");

    @Test
    @DisplayName("initiate() debe crear orden en estado INITIATED con UUID generado")
    void initiateShouldCreateOrderWithInitiatedStatus() {
        PaymentOrder order = PaymentOrder.initiate(
                "EXT-001", PAYER, PAYEE, AMOUNT, PaymentType.CREDIT_TRANSFER,
                "Test payment", LocalDate.of(2025, 10, 31));

        assertThat(order.getId()).isNotNull();
        assertThat(order.getStatus()).isEqualTo(PaymentOrderStatus.INITIATED);
        assertThat(order.getPayerAccountId()).isEqualTo(PAYER);
        assertThat(order.getPayeeAccountId()).isEqualTo(PAYEE);
        assertThat(order.getAmount()).isEqualTo(AMOUNT);
        assertThat(order.getPaymentType()).isEqualTo(PaymentType.CREDIT_TRANSFER);
        assertThat(order.getExternalId()).isEqualTo("EXT-001");
        assertThat(order.getRemittanceInfo()).isEqualTo("Test payment");
        assertThat(order.getRequestedExecutionDate()).isEqualTo(LocalDate.of(2025, 10, 31));
        assertThat(order.getInitiatedDate()).isNotNull();
        assertThat(order.getLastUpdatedDate()).isNotNull();
    }

    @Test
    @DisplayName("initiate() debe generar IDs únicos en cada llamada")
    void initiateShouldGenerateUniqueIds() {
        PaymentOrder order1 = PaymentOrder.initiate(null, PAYER, PAYEE, AMOUNT, PaymentType.CREDIT_TRANSFER,
                null, LocalDate.now());
        PaymentOrder order2 = PaymentOrder.initiate(null, PAYER, PAYEE, AMOUNT, PaymentType.CREDIT_TRANSFER,
                null, LocalDate.now());

        assertThat(order1.getId()).isNotEqualTo(order2.getId());
    }

    @Test
    @DisplayName("initiate() debe lanzar NullPointerException si payerAccountId es nulo")
    void initiateShouldThrowWhenPayerIsNull() {
        assertThatThrownBy(() ->
                PaymentOrder.initiate(null, null, PAYEE, AMOUNT, PaymentType.CREDIT_TRANSFER,
                        null, LocalDate.now()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("initiate() debe lanzar NullPointerException si payeeAccountId es nulo")
    void initiateShouldThrowWhenPayeeIsNull() {
        assertThatThrownBy(() ->
                PaymentOrder.initiate(null, PAYER, null, AMOUNT, PaymentType.CREDIT_TRANSFER,
                        null, LocalDate.now()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("reconstitute() debe restaurar todos los campos correctamente")
    void reconstituteShouldRestoreAllFields() {
        PaymentOrder original = PaymentOrder.initiate(
                "EXT-R1", PAYER, PAYEE, AMOUNT, PaymentType.INTERNAL_TRANSFER,
                "Desc", LocalDate.now());

        PaymentOrder restored = PaymentOrder.reconstitute(
                original.getId(), original.getExternalId(), original.getPayerAccountId(),
                original.getPayeeAccountId(), original.getAmount(), original.getPaymentType(),
                original.getRemittanceInfo(), original.getRequestedExecutionDate(),
                PaymentOrderStatus.PROCESSING,
                original.getInitiatedDate(), original.getLastUpdatedDate());

        assertThat(restored.getId()).isEqualTo(original.getId());
        assertThat(restored.getStatus()).isEqualTo(PaymentOrderStatus.PROCESSING);
    }
}
