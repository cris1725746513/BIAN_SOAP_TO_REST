package com.bian.integration.consumer.adapter.persistence;

import com.bian.integration.consumer.adapter.persistence.entity.PaymentOrderEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.UUID;

/**
 * Repositorio Spring Data R2DBC para la entidad {@link PaymentOrderEntity}.
 * Spring genera la implementación en tiempo de ejecución.
 */
public interface SpringDataPaymentOrderRepository
        extends ReactiveCrudRepository<PaymentOrderEntity, UUID> {
}
