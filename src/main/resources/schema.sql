-- ============================================================================
-- BIAN Payment Initiation Service - Schema DDL
-- Compatible con H2 (local/test) y PostgreSQL (producción)
-- ============================================================================

CREATE TABLE IF NOT EXISTS payment_orders
(
    id                       UUID         NOT NULL PRIMARY KEY,
    payer_account_id         VARCHAR(100) NOT NULL,
    payee_account_id         VARCHAR(100) NOT NULL,
    amount                   DECIMAL(19, 4) NOT NULL,
    currency                 CHAR(3)      NOT NULL,
    payment_type             VARCHAR(30)  NOT NULL,
    status                   VARCHAR(30)  NOT NULL,
    external_id              VARCHAR(100),
    remittance_info          VARCHAR(1000),
    requested_execution_date DATE         NOT NULL,
    initiated_date           TIMESTAMP    NOT NULL,
    last_updated_date        TIMESTAMP    NOT NULL
);
