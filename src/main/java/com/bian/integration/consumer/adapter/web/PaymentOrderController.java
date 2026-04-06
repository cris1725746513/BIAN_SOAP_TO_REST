package com.bian.integration.consumer.adapter.web;

import com.bian.integration.consumer.adapter.web.api.PaymentOrderApi;
import com.bian.integration.consumer.adapter.web.dto.PaymentOrderInitiateRequest;
import com.bian.integration.consumer.adapter.web.dto.PaymentOrderInitiateResponse;
import com.bian.integration.consumer.adapter.web.dto.PaymentOrderRetrieveResponse;
import com.bian.integration.consumer.adapter.web.dto.PaymentOrderStatusResponse;
import com.bian.integration.consumer.adapter.web.mapper.PaymentOrderWebMapper;
import com.bian.integration.consumer.domain.port.input.InitiatePaymentOrderUseCase;
import com.bian.integration.consumer.domain.port.input.RetrievePaymentOrderStatusUseCase;
import com.bian.integration.consumer.domain.port.input.RetrievePaymentOrderUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Adaptador de entrada HTTP - implementa la interfaz generada por openapi-generator.
 * Contract-first: la interfaz {@link PaymentOrderApi} es la fuente de verdad del contrato.
 * Delega la lógica de negocio a los puertos de entrada (use cases).
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class PaymentOrderController implements PaymentOrderApi {

    private final InitiatePaymentOrderUseCase initiateUseCase;
    private final RetrievePaymentOrderUseCase retrieveUseCase;
    private final RetrievePaymentOrderStatusUseCase statusUseCase;
    private final PaymentOrderWebMapper webMapper;

    @Override
    public Mono<ResponseEntity<PaymentOrderInitiateResponse>> initiatePaymentOrder(
            Mono<PaymentOrderInitiateRequest> paymentOrderInitiateRequest,
            ServerWebExchange exchange) {
        return paymentOrderInitiateRequest
                .map(webMapper::toCommand)
                .flatMap(initiateUseCase::initiate)
                .map(webMapper::toInitiateResponse)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @Override
    public Mono<ResponseEntity<PaymentOrderRetrieveResponse>> retrievePaymentOrder(
            UUID paymentOrderId,
            ServerWebExchange exchange) {
        return retrieveUseCase.findById(paymentOrderId)
                .map(webMapper::toRetrieveResponse)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<PaymentOrderStatusResponse>> retrievePaymentOrderStatus(
            UUID paymentOrderId,
            ServerWebExchange exchange) {
        return statusUseCase.findStatusById(paymentOrderId)
                .map(webMapper::toStatusResponse)
                .map(ResponseEntity::ok);
    }
}
