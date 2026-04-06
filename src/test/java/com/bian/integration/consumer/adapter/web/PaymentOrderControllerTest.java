package com.bian.integration.consumer.adapter.web;

import com.bian.integration.consumer.adapter.web.dto.PaymentOrderInitiateRequest;
import com.bian.integration.consumer.adapter.web.dto.PaymentType;
import com.bian.integration.consumer.adapter.web.mapper.PaymentOrderWebMapperImpl;
import com.bian.integration.consumer.application.command.InitiatePaymentOrderCommand;
import com.bian.integration.consumer.domain.exception.PaymentOrderNotFoundException;
import com.bian.integration.consumer.domain.model.Money;
import com.bian.integration.consumer.domain.model.PaymentOrder;
import com.bian.integration.consumer.domain.model.PaymentOrderStatus;
import com.bian.integration.consumer.domain.port.input.InitiatePaymentOrderUseCase;
import com.bian.integration.consumer.domain.port.input.RetrievePaymentOrderStatusUseCase;
import com.bian.integration.consumer.domain.port.input.RetrievePaymentOrderUseCase;
import com.bian.integration.consumer.adapter.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebFluxTest(controllers = PaymentOrderController.class)
@Import({PaymentOrderWebMapperImpl.class, GlobalExceptionHandler.class})
@DisplayName("PaymentOrderController - Web Layer Tests")
class PaymentOrderControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private InitiatePaymentOrderUseCase initiateUseCase;

    @MockitoBean
    private RetrievePaymentOrderUseCase retrieveUseCase;

    @MockitoBean
    private RetrievePaymentOrderStatusUseCase statusUseCase;

    // ── POST /payment-initiation/payment-orders ───────────────────────────────

    @Test
    @DisplayName("POST /payment-orders debe retornar 201 con la orden creada")
    void initiatePaymentOrderShouldReturn201() {
        PaymentOrder order = PaymentOrder.initiate(
                "EXT-001", "ACC-001", "ACC-002",
                new Money(BigDecimal.valueOf(500.00), "EUR"),
                com.bian.integration.consumer.domain.model.PaymentType.CREDIT_TRANSFER,
                "D", LocalDate.now());

        when(initiateUseCase.initiate(any(InitiatePaymentOrderCommand.class)))
                .thenReturn(Mono.just(order));

        PaymentOrderInitiateRequest request = validRequest();

        webTestClient.post()
                .uri("/payment-initiation/payment-orders")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.paymentOrderId").isNotEmpty()
                .jsonPath("$.paymentOrderStatus").isEqualTo(PaymentOrderStatus.INITIATED.name());
    }

    @Test
    @DisplayName("POST /payment-orders debe retornar 400 cuando faltan campos requeridos")
    void initiatePaymentOrderShouldReturn400WhenInvalidBody() {
        PaymentOrderInitiateRequest request = new PaymentOrderInitiateRequest();

        webTestClient.post()
                .uri("/payment-initiation/payment-orders")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    // ── GET /payment-initiation/payment-orders/{id} ───────────────────────────

    @Test
    @DisplayName("GET /payment-orders/{id} debe retornar 200 con la orden")
    void retrievePaymentOrderShouldReturn200() {
        PaymentOrder order = PaymentOrder.initiate(
                null, "ACC-001", "ACC-002",
                new Money(BigDecimal.valueOf(200.00), "USD"),
                com.bian.integration.consumer.domain.model.PaymentType.INSTANT_PAYMENT,
                null, LocalDate.now());

        when(retrieveUseCase.findById(order.getId())).thenReturn(Mono.just(order));

        webTestClient.get()
                .uri("/payment-initiation/payment-orders/{id}", order.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.paymentOrderId").isEqualTo(order.getId().toString())
                .jsonPath("$.paymentOrderStatus").isEqualTo(PaymentOrderStatus.INITIATED.name());
    }

    @Test
    @DisplayName("GET /payment-orders/{id} debe retornar 404 cuando no existe")
    void retrievePaymentOrderShouldReturn404WhenNotFound() {
        UUID missingId = UUID.randomUUID();
        when(retrieveUseCase.findById(missingId))
                .thenReturn(Mono.error(new PaymentOrderNotFoundException(missingId)));

        webTestClient.get()
                .uri("/payment-initiation/payment-orders/{id}", missingId)
                .exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    // ── GET /payment-initiation/payment-orders/{id}/status ────────────────────

    @Test
    @DisplayName("GET /payment-orders/{id}/status debe retornar 200 con el estado")
    void retrievePaymentOrderStatusShouldReturn200() {
        PaymentOrder order = PaymentOrder.initiate(
                null, "A", "B", new Money(BigDecimal.ONE, "EUR"),
                com.bian.integration.consumer.domain.model.PaymentType.CREDIT_TRANSFER,
                null, LocalDate.now());

        when(statusUseCase.findStatusById(order.getId())).thenReturn(Mono.just(order));

        webTestClient.get()
                .uri("/payment-initiation/payment-orders/{id}/status", order.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.paymentOrderId").isEqualTo(order.getId().toString())
                .jsonPath("$.paymentOrderStatus").isEqualTo(PaymentOrderStatus.INITIATED.name());
    }

    @Test
    @DisplayName("GET /payment-orders/{id}/status debe retornar 404 cuando no existe")
    void retrievePaymentOrderStatusShouldReturn404WhenNotFound() {
        UUID missingId = UUID.randomUUID();
        when(statusUseCase.findStatusById(missingId))
                .thenReturn(Mono.error(new PaymentOrderNotFoundException(missingId)));

        webTestClient.get()
                .uri("/payment-initiation/payment-orders/{id}/status", missingId)
                .exchange()
                .expectStatus().isNotFound();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private PaymentOrderInitiateRequest validRequest() {
        return new PaymentOrderInitiateRequest()
                .externalId("EXT-001")
                .payerAccountId("ACC-001")
                .payeeAccountId("ACC-002")
                .paymentAmount(BigDecimal.valueOf(500.00))
                .currency("EUR")
                .paymentType(PaymentType.CREDIT_TRANSFER)
                .remittanceInfo("Test payment")
                .requestedExecutionDate(LocalDate.of(2025, 10, 31));
    }
}
