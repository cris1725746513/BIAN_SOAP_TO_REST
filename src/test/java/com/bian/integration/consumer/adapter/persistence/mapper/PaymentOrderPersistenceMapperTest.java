package com.bian.integration.consumer.adapter.persistence.mapper;

import com.bian.integration.consumer.adapter.persistence.entity.PaymentOrderEntity;
import com.bian.integration.consumer.domain.model.Money;
import com.bian.integration.consumer.domain.model.PaymentOrder;
import com.bian.integration.consumer.domain.model.PaymentOrderStatus;
import com.bian.integration.consumer.domain.model.PaymentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PaymentOrderPersistenceMapper - Mapper Tests")
class PaymentOrderPersistenceMapperTest {

    private PaymentOrderPersistenceMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(PaymentOrderPersistenceMapper.class);
    }

    @Test
    @DisplayName("toEntity() debe convertir el dominio a entidad con campos aplanados")
    void toEntityShouldFlattenMoneyFields() {
        PaymentOrder order = PaymentOrder.initiate(
                "EXT-X", "ACC-001", "ACC-002",
                new Money(BigDecimal.valueOf(350.75), "EUR"),
                PaymentType.CREDIT_TRANSFER,
                "Description", LocalDate.of(2025, 10, 31));

        PaymentOrderEntity entity = mapper.toEntity(order);

        assertThat(entity.getId()).isEqualTo(order.getId());
        assertThat(entity.getPayerAccountId()).isEqualTo("ACC-001");
        assertThat(entity.getPayeeAccountId()).isEqualTo("ACC-002");
        assertThat(entity.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(350.75));
        assertThat(entity.getCurrency()).isEqualTo("EUR");
        assertThat(entity.getPaymentType()).isEqualTo("CREDIT_TRANSFER");
        assertThat(entity.getStatus()).isEqualTo("INITIATED");
        assertThat(entity.getExternalId()).isEqualTo("EXT-X");
        assertThat(entity.getRemittanceInfo()).isEqualTo("Description");
        assertThat(entity.getRequestedExecutionDate()).isEqualTo(LocalDate.of(2025, 10, 31));
        assertThat(entity.getInitiatedDate()).isNotNull();
    }

    @Test
    @DisplayName("toDomain() debe reconstruir el aggregate root correctamente")
    void toDomainShouldReconstructAggregateRoot() {
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        PaymentOrderEntity entity = PaymentOrderEntity.builder()
                .id(id)
                .payerAccountId("ACC-X")
                .payeeAccountId("ACC-Y")
                .amount(BigDecimal.valueOf(1200.00))
                .currency("GBP")
                .paymentType("DIRECT_DEBIT")
                .status("PENDING")
                .externalId("EXT-R")
                .remittanceInfo("D")
                .requestedExecutionDate(LocalDate.of(2025, 10, 31))
                .initiatedDate(now)
                .lastUpdatedDate(now)
                .build();

        PaymentOrder domain = mapper.toDomain(entity);

        assertThat(domain.getId()).isEqualTo(id);
        assertThat(domain.getPayerAccountId()).isEqualTo("ACC-X");
        assertThat(domain.getAmount().amount()).isEqualByComparingTo(BigDecimal.valueOf(1200.00));
        assertThat(domain.getAmount().currency()).isEqualTo("GBP");
        assertThat(domain.getPaymentType()).isEqualTo(PaymentType.DIRECT_DEBIT);
        assertThat(domain.getStatus()).isEqualTo(PaymentOrderStatus.PENDING);
        assertThat(domain.getInitiatedDate()).isEqualTo(now.atOffset(ZoneOffset.UTC));
    }

    @Test
    @DisplayName("toLocalDateTime() debe convertir OffsetDateTime a LocalDateTime UTC")
    void toLocalDateTimeShouldConvertCorrectly() {
        OffsetDateTime input = OffsetDateTime.of(2024, 4, 1, 12, 0, 0, 0, ZoneOffset.ofHours(2));

        LocalDateTime result = mapper.toLocalDateTime(input);

        assertThat(result).isEqualTo(LocalDateTime.of(2024, 4, 1, 10, 0, 0, 0));
    }

    @Test
    @DisplayName("toOffsetDateTime() debe retornar null cuando la entrada es null")
    void toOffsetDateTimeShouldHandleNull() {
        assertThat(mapper.toOffsetDateTime(null)).isNull();
    }
}
