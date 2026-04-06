package com.bian.integration.consumer.application.service;

import com.bian.integration.consumer.application.command.InitiatePaymentOrderCommand;
import com.bian.integration.consumer.domain.exception.PaymentOrderNotFoundException;
import com.bian.integration.consumer.domain.model.Money;
import com.bian.integration.consumer.domain.model.PaymentOrder;
import com.bian.integration.consumer.domain.port.input.InitiatePaymentOrderUseCase;
import com.bian.integration.consumer.domain.port.input.RetrievePaymentOrderStatusUseCase;
import com.bian.integration.consumer.domain.port.input.RetrievePaymentOrderUseCase;
import com.bian.integration.consumer.domain.port.output.PaymentOrderOutputPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Servicio de aplicación que orquesta los casos de uso del dominio Payment Initiation.
 * Implementa los tres puertos de entrada, delegando la lógica al dominio
 * y la persistencia al puerto de salida.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentOrderService
        implements InitiatePaymentOrderUseCase,
        RetrievePaymentOrderUseCase,
        RetrievePaymentOrderStatusUseCase {

    private final PaymentOrderOutputPort paymentOrderOutputPort;

    @Override
    public Mono<PaymentOrder> initiate(InitiatePaymentOrderCommand command) {
        log.info("Iniciando orden de pago para cuenta ordenante: {}", command.payerAccountId());

        PaymentOrder order = PaymentOrder.initiate(
                command.externalId(),
                command.payerAccountId(),
                command.payeeAccountId(),
                new Money(command.paymentAmount(), command.currency()),
                command.paymentType(),
                command.remittanceInfo(),
                command.requestedExecutionDate());

        return paymentOrderOutputPort.save(order)
                .doOnSuccess(saved -> log.info("Orden de pago iniciada con id: {}", saved.getId()));
    }

    @Override
    public Mono<PaymentOrder> findById(UUID paymentOrderId) {
        log.debug("Recuperando orden de pago con id: {}", paymentOrderId);
        return paymentOrderOutputPort.findById(paymentOrderId)
                .switchIfEmpty(Mono.error(new PaymentOrderNotFoundException(paymentOrderId)));
    }

    @Override
    public Mono<PaymentOrder> findStatusById(UUID paymentOrderId) {
        log.debug("Recuperando estado de orden de pago con id: {}", paymentOrderId);
        return findById(paymentOrderId);
    }
}
