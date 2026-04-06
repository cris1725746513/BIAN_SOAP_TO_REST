package com.bian.integration.consumer.domain.model;

/**
 * Estado del ciclo de vida de una orden de pago (BIAN lifecycle).
 * Alineado con el Service Domain Payment Initiation.
 */
public enum PaymentOrderStatus {
    /** Orden creada, pendiente de validación. */
    INITIATED,
    /** En proceso de validación/autorización. */
    PENDING,
    /** Autorizada, pendiente de ejecución. */
    AUTHORIZED,
    /** En ejecución en el sistema core. */
    PROCESSING,
    /** Completada con éxito. */
    COMPLETED,
    /** Rechazada por reglas de negocio. */
    REJECTED,
    /** Cancelada por el iniciador. */
    CANCELLED
}
