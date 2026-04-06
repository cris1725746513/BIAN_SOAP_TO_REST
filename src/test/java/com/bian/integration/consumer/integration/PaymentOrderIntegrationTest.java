package com.bian.integration.consumer.integration;

import com.bian.integration.consumer.adapter.web.dto.PaymentOrderInitiateRequest;
import com.bian.integration.consumer.adapter.web.dto.PaymentOrderInitiateResponse;
import com.bian.integration.consumer.adapter.web.dto.PaymentOrderRetrieveResponse;
import com.bian.integration.consumer.adapter.web.dto.PaymentOrderStatus;
import com.bian.integration.consumer.adapter.web.dto.PaymentOrderStatusResponse;
import com.bian.integration.consumer.adapter.web.dto.PaymentType;
import com.bian.integration.consumer.ConsumerApplication;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test de integración End-to-End con H2 in-memory.
 * Ejecuta el stack completo: HTTP → Controller → Service → R2DBC → H2.
 */
@SpringBootTest(classes = ConsumerApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("PaymentOrder - Integration Tests (E2E)")
class PaymentOrderIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    // ── Initiate ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("E2E: POST debe crear una orden y retornar 201")
    void shouldInitiatePaymentOrderAndReturn201() {
        PaymentOrderInitiateRequest request = validRequest();

        PaymentOrderInitiateResponse response = webTestClient.post()
                .uri("/payment-initiation/payment-orders")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(PaymentOrderInitiateResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(response).isNotNull();
        assertThat(response.getPaymentOrderId()).isNotNull();
        assertThat(response.getPaymentOrderStatus()).isEqualTo(PaymentOrderStatus.INITIATED);
        assertThat(response.getInitiatedDate()).isNotNull();
    }

    // ── Retrieve ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("E2E: POST + GET debe recuperar la orden creada")
    void shouldRetrievePaymentOrderAfterInitiation() {
        PaymentOrderInitiateResponse created = initiateOrder();
        UUID id = created.getPaymentOrderId();

        PaymentOrderRetrieveResponse retrieved = webTestClient.get()
                .uri("/payment-initiation/payment-orders/{id}", id)
                .exchange()
                .expectStatus().isOk()
                .expectBody(PaymentOrderRetrieveResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(retrieved).isNotNull();
        assertThat(retrieved.getPaymentOrderId()).isEqualTo(id);
        assertThat(retrieved.getPayerAccountId()).isEqualTo("ACC-001");
        assertThat(retrieved.getPayeeAccountId()).isEqualTo("ACC-002");
        assertThat(retrieved.getPaymentAmount()).isEqualByComparingTo(BigDecimal.valueOf(1500.75));
        assertThat(retrieved.getCurrency()).isEqualTo("EUR");
        assertThat(retrieved.getPaymentOrderStatus()).isEqualTo(PaymentOrderStatus.INITIATED);
    }

    // ── Retrieve Status ───────────────────────────────────────────────────────

    @Test
    @DisplayName("E2E: POST + GET status debe retornar solo el estado")
    void shouldRetrievePaymentOrderStatusAfterInitiation() {
        PaymentOrderInitiateResponse created = initiateOrder();
        UUID id = created.getPaymentOrderId();

        PaymentOrderStatusResponse status = webTestClient.get()
                .uri("/payment-initiation/payment-orders/{id}/status", id)
                .exchange()
                .expectStatus().isOk()
                .expectBody(PaymentOrderStatusResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(status).isNotNull();
        assertThat(status.getPaymentOrderId()).isEqualTo(id);
        assertThat(status.getPaymentOrderStatus()).isEqualTo(PaymentOrderStatus.INITIATED);
    }

    // ── Error Cases ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("E2E: GET /payment-orders/{id} con UUID inexistente debe retornar 404 RFC7807")
    void shouldReturn404ForUnknownId() {
        webTestClient.get()
                .uri("/payment-initiation/payment-orders/{id}", UUID.randomUUID())
                .exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.title").isEqualTo("Payment Order Not Found");
    }

    @Test
    @DisplayName("E2E: POST con body inválido debe retornar 400 RFC7807")
    void shouldReturn400ForInvalidRequest() {
        webTestClient.post()
                .uri("/payment-initiation/payment-orders")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new PaymentOrderInitiateRequest())
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private PaymentOrderInitiateResponse initiateOrder() {
        return webTestClient.post()
                .uri("/payment-initiation/payment-orders")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(validRequest())
                .exchange()
                .expectStatus().isCreated()
                .expectBody(PaymentOrderInitiateResponse.class)
                .returnResult()
                .getResponseBody();
    }

    private PaymentOrderInitiateRequest validRequest() {
        return new PaymentOrderInitiateRequest()
                .externalId("EXT-123")
                .payerAccountId("ACC-001")
                .payeeAccountId("ACC-002")
                .paymentAmount(BigDecimal.valueOf(1500.75))
                .currency("EUR")
                .paymentType(PaymentType.CREDIT_TRANSFER)
                .remittanceInfo("Pago proveedor - Factura INV-2024-001")
                .requestedExecutionDate(LocalDate.of(2025, 10, 31));
    }
}
