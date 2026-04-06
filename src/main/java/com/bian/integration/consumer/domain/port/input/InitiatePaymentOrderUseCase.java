package com.bian.integration.consumer.domain.port.input;

import com.bian.integration.consumer.application.command.InitiatePaymentOrderCommand;
import com.bian.integration.consumer.domain.model.PaymentOrder;
import reactor.core.publisher.Mono;

/**
 * Puerto de entrada: caso de uso para iniciar una orden de pago.
 * Representa la operación BIAN "Initiate" sobre el BQ PaymentOrder.
 */
public interface InitiatePaymentOrderUseCase {

    Mono<PaymentOrder> initiate(InitiatePaymentOrderCommand command);
}
