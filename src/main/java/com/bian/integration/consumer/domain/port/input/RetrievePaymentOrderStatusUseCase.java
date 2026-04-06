package com.bian.integration.consumer.domain.port.input;

import com.bian.integration.consumer.domain.model.PaymentOrder;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Puerto de entrada: caso de uso para recuperar el estado de una orden de pago.
 * Representa la operación BIAN "Retrieve Status" sobre el BQ PaymentOrder.
 */
public interface RetrievePaymentOrderStatusUseCase {

    Mono<PaymentOrder> findStatusById(UUID paymentOrderId);
}
