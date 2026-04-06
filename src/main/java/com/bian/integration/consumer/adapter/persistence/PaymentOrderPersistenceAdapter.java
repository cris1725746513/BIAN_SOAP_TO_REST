package com.bian.integration.consumer.adapter.persistence;

import com.bian.integration.consumer.adapter.persistence.mapper.PaymentOrderPersistenceMapper;
import com.bian.integration.consumer.domain.model.PaymentOrder;
import com.bian.integration.consumer.domain.port.output.PaymentOrderOutputPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Adaptador de salida: implementación reactiva del puerto de persistencia.
 * Traduce entre el dominio y la capa de datos R2DBC.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentOrderPersistenceAdapter implements PaymentOrderOutputPort {

    private final SpringDataPaymentOrderRepository repository;
    private final PaymentOrderPersistenceMapper mapper;

    @Override
    public Mono<PaymentOrder> save(PaymentOrder paymentOrder) {
        return Mono.just(paymentOrder)
                .map(mapper::toEntity)
                .flatMap(repository::save)
                .map(mapper::toDomain)
                .doOnSuccess(saved -> log.debug("Orden de pago persistida con id: {}", saved.getId()));
    }

    @Override
    public Mono<PaymentOrder> findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }
}
