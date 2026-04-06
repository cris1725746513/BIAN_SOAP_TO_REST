package com.bian.integration.consumer.adapter.persistence.mapper;

import com.bian.integration.consumer.adapter.persistence.entity.PaymentOrderEntity;
import com.bian.integration.consumer.domain.model.Money;
import com.bian.integration.consumer.domain.model.PaymentOrder;
import com.bian.integration.consumer.domain.model.PaymentOrderStatus;
import com.bian.integration.consumer.domain.model.PaymentType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Mapper de capa de persistencia: convierte entre el dominio y la entidad R2DBC.
 * Aísla el modelo de dominio de los detalles de almacenamiento.
 */
@Mapper(componentModel = "spring")
public interface PaymentOrderPersistenceMapper {

    /**
     * Convierte el aggregate root a la entidad de persistencia.
     */
    @Mapping(source = "amount.amount", target = "amount")
    @Mapping(source = "amount.currency", target = "currency")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "paymentType", target = "paymentType")
    @Mapping(source = "externalId", target = "externalId")
    @Mapping(source = "remittanceInfo", target = "remittanceInfo")
    @Mapping(source = "requestedExecutionDate", target = "requestedExecutionDate")
    @Mapping(source = "initiatedDate", target = "initiatedDate")
    @Mapping(source = "lastUpdatedDate", target = "lastUpdatedDate")
    PaymentOrderEntity toEntity(PaymentOrder domain);

    /**
     * Reconstituye el aggregate root desde la entidad de persistencia.
     */
    default PaymentOrder toDomain(PaymentOrderEntity entity) {
        return PaymentOrder.reconstitute(
                entity.getId(),
                entity.getExternalId(),
                entity.getPayerAccountId(),
                entity.getPayeeAccountId(),
                new Money(entity.getAmount(), entity.getCurrency()),
                PaymentType.valueOf(entity.getPaymentType()),
                entity.getRemittanceInfo(),
                entity.getRequestedExecutionDate(),
                PaymentOrderStatus.valueOf(entity.getStatus()),
                toOffsetDateTime(entity.getInitiatedDate()),
                toOffsetDateTime(entity.getLastUpdatedDate()));
    }

    /**
     * Convierte OffsetDateTime a LocalDateTime (UTC) para almacenamiento en H2/PostgreSQL TIMESTAMP.
     */
    default LocalDateTime toLocalDateTime(OffsetDateTime offsetDateTime) {
        if (offsetDateTime == null) {
            return null;
        }
        return offsetDateTime.withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();
    }

    /**
     * Asume que los valores almacenados en BD están en UTC.
     */
    default OffsetDateTime toOffsetDateTime(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return localDateTime.atOffset(ZoneOffset.UTC);
    }

    default String fromStatus(PaymentOrderStatus status) {
        return status != null ? status.name() : null;
    }

    default String fromPaymentType(PaymentType paymentType) {
        return paymentType != null ? paymentType.name() : null;
    }
}
