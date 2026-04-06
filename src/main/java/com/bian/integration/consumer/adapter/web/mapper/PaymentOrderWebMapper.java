package com.bian.integration.consumer.adapter.web.mapper;

import com.bian.integration.consumer.adapter.web.dto.PaymentOrderInitiateRequest;
import com.bian.integration.consumer.adapter.web.dto.PaymentOrderInitiateResponse;
import com.bian.integration.consumer.adapter.web.dto.PaymentOrderRetrieveResponse;
import com.bian.integration.consumer.adapter.web.dto.PaymentOrderStatusResponse;
import com.bian.integration.consumer.adapter.web.dto.PaymentType;
import com.bian.integration.consumer.application.command.InitiatePaymentOrderCommand;
import com.bian.integration.consumer.domain.model.PaymentOrder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper de capa web: convierte entre DTOs generados (OpenAPI) y el modelo de dominio.
 * Garantiza el desacoplamiento entre la capa de presentación y el dominio.
 */
@Mapper(componentModel = "spring")
public interface PaymentOrderWebMapper {

    /**
     * Convierte la solicitud HTTP en un comando de aplicación.
     */
    @Mapping(source = "externalId", target = "externalId")
    @Mapping(source = "paymentAmount", target = "paymentAmount")
    @Mapping(source = "currency", target = "currency")
    @Mapping(source = "paymentType", target = "paymentType")
    @Mapping(source = "remittanceInfo", target = "remittanceInfo")
    @Mapping(source = "requestedExecutionDate", target = "requestedExecutionDate")
    InitiatePaymentOrderCommand toCommand(PaymentOrderInitiateRequest request);

    /**
     * Convierte el aggregate root en la respuesta de iniciación.
     */
    @Mapping(source = "id", target = "paymentOrderId")
    @Mapping(source = "externalId", target = "externalId")
    @Mapping(source = "status", target = "paymentOrderStatus")
    PaymentOrderInitiateResponse toInitiateResponse(PaymentOrder order);

    /**
     * Convierte el aggregate root en la respuesta de recuperación completa.
     */
    @Mapping(source = "id", target = "paymentOrderId")
    @Mapping(source = "amount.amount", target = "paymentAmount")
    @Mapping(source = "amount.currency", target = "currency")
    @Mapping(source = "status", target = "paymentOrderStatus")
    @Mapping(source = "externalId", target = "externalId")
    @Mapping(source = "remittanceInfo", target = "remittanceInfo")
    @Mapping(source = "requestedExecutionDate", target = "requestedExecutionDate")
    PaymentOrderRetrieveResponse toRetrieveResponse(PaymentOrder order);

    /**
     * Convierte el aggregate root en la respuesta de estado.
     */
    @Mapping(source = "id", target = "paymentOrderId")
    @Mapping(source = "status", target = "paymentOrderStatus")
    @Mapping(target = "statusReason", ignore = true)
    PaymentOrderStatusResponse toStatusResponse(PaymentOrder order);

    // ── Enumeraciones: mismo nombre en ambos lados, MapStruct las mapea automáticamente

    /**
     * Mapea el enum del DTO (generado) al enum del dominio.
     */
    default com.bian.integration.consumer.domain.model.PaymentType toDomainPaymentType(PaymentType dto) {
        if (dto == null) {
            return null;
        }
        return com.bian.integration.consumer.domain.model.PaymentType.valueOf(dto.name());
    }

    /**
     * Mapea el enum del dominio al enum del DTO (generado).
     */
    default PaymentType toDtoPaymentType(com.bian.integration.consumer.domain.model.PaymentType domain) {
        if (domain == null) {
            return null;
        }
        return PaymentType.valueOf(domain.name());
    }

    /**
     * Mapea el estado del dominio al estado del DTO (generado).
     */
    default com.bian.integration.consumer.adapter.web.dto.PaymentOrderStatus toDtoStatus(
            com.bian.integration.consumer.domain.model.PaymentOrderStatus domain) {
        if (domain == null) {
            return null;
        }
        return com.bian.integration.consumer.adapter.web.dto.PaymentOrderStatus.valueOf(domain.name());
    }
}
