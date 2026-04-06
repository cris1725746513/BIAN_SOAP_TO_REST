package com.bian.integration.consumer.domain.port.output;

import com.bian.integration.consumer.domain.model.PaymentOrder;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Puerto de salida: abstracción del repositorio de órdenes de pago.
 * Desacopla el dominio de la implementación concreta de persistencia.
 */
public interface PaymentOrderOutputPort {

    Mono<PaymentOrder> save(PaymentOrder paymentOrder);

    Mono<PaymentOrder> findById(UUID id);
}
