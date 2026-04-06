package com.bian.integration.consumer.application.service;

import com.bian.integration.consumer.application.command.InitiatePaymentOrderCommand;
import com.bian.integration.consumer.domain.exception.PaymentOrderNotFoundException;
import com.bian.integration.consumer.domain.model.Money;
import com.bian.integration.consumer.domain.model.PaymentOrder;
import com.bian.integration.consumer.domain.model.PaymentOrderStatus;
import com.bian.integration.consumer.domain.model.PaymentType;
import com.bian.integration.consumer.domain.port.output.PaymentOrderOutputPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentOrderService - Application Service")
class PaymentOrderServiceTest {

    @Mock
    private PaymentOrderOutputPort outputPort;

    @InjectMocks
    private PaymentOrderService service;

    // ── initiate ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("initiate() debe guardar y retornar la orden en estado INITIATED")
    void initiateShouldSaveAndReturnOrder() {
        InitiatePaymentOrderCommand command = new InitiatePaymentOrderCommand(
                "EXT-X", "ACC-001", "ACC-002", BigDecimal.valueOf(200.00),
                "EUR", PaymentType.CREDIT_TRANSFER, "Test", LocalDate.now());

        when(outputPort.save(any(PaymentOrder.class)))
                .thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(service.initiate(command))
                .assertNext(order -> {
                    assertThat(order.getId()).isNotNull();
                    assertThat(order.getStatus()).isEqualTo(PaymentOrderStatus.INITIATED);
                    assertThat(order.getPayerAccountId()).isEqualTo("ACC-001");
                    assertThat(order.getAmount()).isEqualTo(new Money(BigDecimal.valueOf(200.00), "EUR"));
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("initiate() debe propagar error cuando el repositorio falla")
    void initiateShouldPropagateRepositoryError() {
        InitiatePaymentOrderCommand command = new InitiatePaymentOrderCommand(
                null, "ACC-001", "ACC-002", BigDecimal.valueOf(100.00),
                "EUR", PaymentType.DIRECT_DEBIT, null, LocalDate.now());

        when(outputPort.save(any(PaymentOrder.class)))
                .thenReturn(Mono.error(new RuntimeException("DB error")));

        StepVerifier.create(service.initiate(command))
                .expectErrorMessage("DB error")
                .verify();
    }

    // ── findById ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findById() debe retornar la orden cuando existe")
    void findByIdShouldReturnOrderWhenFound() {
        PaymentOrder order = PaymentOrder.initiate(
                null, "ACC-001", "ACC-002",
                new Money(BigDecimal.TEN, "USD"),
                PaymentType.INSTANT_PAYMENT, null, LocalDate.now());

        when(outputPort.findById(order.getId())).thenReturn(Mono.just(order));

        StepVerifier.create(service.findById(order.getId()))
                .assertNext(found -> assertThat(found.getId()).isEqualTo(order.getId()))
                .verifyComplete();
    }

    @Test
    @DisplayName("findById() debe lanzar PaymentOrderNotFoundException cuando no existe")
    void findByIdShouldThrowNotFoundWhenAbsent() {
        UUID missingId = UUID.randomUUID();
        when(outputPort.findById(missingId)).thenReturn(Mono.empty());

        StepVerifier.create(service.findById(missingId))
                .expectErrorSatisfies(err -> {
                    assertThat(err).isInstanceOf(PaymentOrderNotFoundException.class);
                    assertThat(err.getMessage()).contains(missingId.toString());
                })
                .verify();
    }

    // ── findStatusById ────────────────────────────────────────────────────────

    @Test
    @DisplayName("findStatusById() debe delegar en findById")
    void findStatusByIdShouldDelegateToFindById() {
        PaymentOrder order = PaymentOrder.initiate(
                null, "ACC-X", "ACC-Y", new Money(BigDecimal.ONE, "GBP"),
                PaymentType.INTERNAL_TRANSFER, null, LocalDate.now());

        when(outputPort.findById(order.getId())).thenReturn(Mono.just(order));

        StepVerifier.create(service.findStatusById(order.getId()))
                .assertNext(found -> assertThat(found.getStatus()).isEqualTo(PaymentOrderStatus.INITIATED))
                .verifyComplete();
    }
}
