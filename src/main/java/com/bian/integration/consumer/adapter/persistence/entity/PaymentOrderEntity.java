package com.bian.integration.consumer.adapter.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidad de persistencia para la tabla {@code payment_orders}.
 * Implementa {@link Persistable} para que Spring Data R2DBC distinga INSERT de UPDATE
 * cuando el ID es proporcionado por el dominio (no autogenerado por la BD).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("payment_orders")
public class PaymentOrderEntity implements Persistable<UUID> {

    @Id
    @Column("id")
    private UUID id;

    @Column("payer_account_id")
    private String payerAccountId;

    @Column("payee_account_id")
    private String payeeAccountId;

    @Column("amount")
    private BigDecimal amount;

    @Column("currency")
    private String currency;

    @Column("payment_type")
    private String paymentType;

    @Column("status")
    private String status;

    @Column("external_id")
    private String externalId;

    @Column("remittance_info")
    private String remittanceInfo;

    @Column("requested_execution_date")
    private LocalDate requestedExecutionDate;

    @Column("initiated_date")
    private LocalDateTime initiatedDate;

    @Column("last_updated_date")
    private LocalDateTime lastUpdatedDate;

    /**
     * Indica a Spring Data R2DBC que este registro es nuevo (INSERT).
     * Cuando la entidad se carga desde BD, Spring Data usa el constructor sin args,
     * por lo que este campo queda en {@code false} (valor por defecto de boolean).
     * Cuando se construye con el Builder (para persistir por primera vez), el
     * {@code @Builder.Default} garantiza que sea {@code true}.
     */
    @Transient
    @Builder.Default
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private boolean newRecord = true;

    @Override
    public boolean isNew() {
        return newRecord;
    }
}

