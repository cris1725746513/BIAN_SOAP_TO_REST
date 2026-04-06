package com.bian.integration.consumer.adapter.web.mapper;

import com.bian.integration.consumer.adapter.web.dto.PaymentOrderInitiateRequest;
import com.bian.integration.consumer.adapter.web.dto.PaymentOrderInitiateResponse;
import com.bian.integration.consumer.adapter.web.dto.PaymentOrderRetrieveResponse;
import com.bian.integration.consumer.adapter.web.dto.PaymentOrderStatusResponse;
import com.bian.integration.consumer.adapter.web.dto.PaymentType;
import com.bian.integration.consumer.application.command.InitiatePaymentOrderCommand;
import com.bian.integration.consumer.domain.model.Money;
import com.bian.integration.consumer.domain.model.PaymentOrder;
import com.bian.integration.consumer.domain.model.PaymentOrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PaymentOrderWebMapper - Mapper Tests")
class PaymentOrderWebMapperTest {

    private PaymentOrderWebMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(PaymentOrderWebMapper.class);
    }

    @Test
    @DisplayName("toCommand() debe mapear el DTO de request al command correcto")
    void toCommandShouldMapRequestToCommand() {
        PaymentOrderInitiateRequest request = new PaymentOrderInitiateRequest()
                .externalId("EXT-001")
                .payerAccountId("ACC-001")
                .payeeAccountId("ACC-002")
                .paymentAmount(BigDecimal.valueOf(250.00))
                .currency("EUR")
                .paymentType(PaymentType.CREDIT_TRANSFER)
                .remittanceInfo("Test")
                .requestedExecutionDate(LocalDate.of(2025, 10, 31));

        InitiatePaymentOrderCommand command = mapper.toCommand(request);

        assertThat(command.payerAccountId()).isEqualTo("ACC-001");
        assertThat(command.payeeAccountId()).isEqualTo("ACC-002");
        assertThat(command.paymentAmount()).isEqualByComparingTo(BigDecimal.valueOf(250.00));
        assertThat(command.currency()).isEqualTo("EUR");
        assertThat(command.paymentType()).isEqualTo(
                com.bian.integration.consumer.domain.model.PaymentType.CREDIT_TRANSFER);
        assertThat(command.externalId()).isEqualTo("EXT-001");
        assertThat(command.remittanceInfo()).isEqualTo("Test");
        assertThat(command.requestedExecutionDate()).isEqualTo(LocalDate.of(2025, 10, 31));
    }

    @Test
    @DisplayName("toInitiateResponse() debe mapear el dominio a la respuesta de iniciación")
    void toInitiateResponseShouldMapDomainToResponse() {
        PaymentOrder order = PaymentOrder.initiate(
                "EXT-001", "ACC-001", "ACC-002",
                new Money(BigDecimal.valueOf(100.00), "EUR"),
                com.bian.integration.consumer.domain.model.PaymentType.CREDIT_TRANSFER,
                "Desc", LocalDate.now());

        PaymentOrderInitiateResponse response = mapper.toInitiateResponse(order);

        assertThat(response.getPaymentOrderId()).isEqualTo(order.getId());
        assertThat(response.getPaymentOrderStatus().name()).isEqualTo(PaymentOrderStatus.INITIATED.name());
        assertThat(response.getInitiatedDate()).isNotNull();
    }

    @Test
    @DisplayName("toRetrieveResponse() debe mapear todos los campos del dominio correctamente")
    void toRetrieveResponseShouldMapAllDomainFields() {
        PaymentOrder order = PaymentOrder.initiate(
                "EXT-A", "ACC-A", "ACC-B",
                new Money(BigDecimal.valueOf(999.99), "USD"),
                com.bian.integration.consumer.domain.model.PaymentType.INSTANT_PAYMENT,
                "Instant payment test", LocalDate.now());

        PaymentOrderRetrieveResponse response = mapper.toRetrieveResponse(order);

        assertThat(response.getPaymentOrderId()).isEqualTo(order.getId());
        assertThat(response.getPayerAccountId()).isEqualTo("ACC-A");
        assertThat(response.getPayeeAccountId()).isEqualTo("ACC-B");
        assertThat(response.getPaymentAmount()).isEqualByComparingTo(BigDecimal.valueOf(999.99));
        assertThat(response.getCurrency()).isEqualTo("USD");
        assertThat(response.getPaymentType()).isEqualTo(PaymentType.INSTANT_PAYMENT);
    }

    @Test
    @DisplayName("toStatusResponse() debe mapear el estado del dominio correctamente")
    void toStatusResponseShouldMapStatus() {
        PaymentOrder order = PaymentOrder.initiate(
                null, "A", "B", new Money(BigDecimal.ONE, "GBP"),
                com.bian.integration.consumer.domain.model.PaymentType.INTERNAL_TRANSFER,
                null, LocalDate.now());

        PaymentOrderStatusResponse response = mapper.toStatusResponse(order);

        assertThat(response.getPaymentOrderId()).isEqualTo(order.getId());
        assertThat(response.getPaymentOrderStatus().name()).isEqualTo(PaymentOrderStatus.INITIATED.name());
    }
}
