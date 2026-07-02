-- V10: finance Schema 表结构

CREATE TABLE finance.payment_order (
    id                  BIGINT PRIMARY KEY,
    tenant_id           BIGINT         NOT NULL,
    payment_no          VARCHAR(32)    NOT NULL,
    enrollment_order_id BIGINT         NOT NULL,
    student_id          BIGINT,
    amount              DECIMAL(12,2)  NOT NULL,
    pay_method          VARCHAR(16)    NOT NULL DEFAULT 'OFFLINE',
    pay_status          VARCHAR(16)    NOT NULL DEFAULT 'SUCCESS',
    paid_at             TIMESTAMP      NOT NULL DEFAULT NOW(),
    transaction_ref     VARCHAR(128),
    created_at          TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP      NOT NULL DEFAULT NOW(),
    created_by          BIGINT,
    updated_by          BIGINT,
    deleted             SMALLINT       NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, payment_no),
    UNIQUE (tenant_id, enrollment_order_id)
);

CREATE TABLE finance.escrow_account (
    id                  BIGINT PRIMARY KEY,
    tenant_id           BIGINT         NOT NULL,
    student_id          BIGINT,
    order_id            BIGINT         NOT NULL,
    total_prepaid       DECIMAL(12,2)  NOT NULL DEFAULT 0,
    total_recognized    DECIMAL(12,2)  NOT NULL DEFAULT 0,
    total_refunded      DECIMAL(12,2)  NOT NULL DEFAULT 0,
    refundable_balance  DECIMAL(12,2)  NOT NULL DEFAULT 0,
    account_status      VARCHAR(16)    NOT NULL DEFAULT 'ACTIVE',
    version             INT            NOT NULL DEFAULT 0,
    created_at          TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP      NOT NULL DEFAULT NOW(),
    created_by          BIGINT,
    updated_by          BIGINT,
    deleted             SMALLINT       NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, order_id)
);

CREATE INDEX idx_escrow_student ON finance.escrow_account (tenant_id, student_id);

CREATE TABLE finance.escrow_ledger (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT         NOT NULL,
    account_id      BIGINT         NOT NULL,
    entry_type      VARCHAR(16)    NOT NULL,
    amount          DECIMAL(12,2)  NOT NULL,
    balance_after   DECIMAL(12,2)  NOT NULL,
    ref_type        VARCHAR(32),
    ref_id          BIGINT,
    remark          VARCHAR(256),
    created_at      TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP      NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT       NOT NULL DEFAULT 0
);

CREATE INDEX idx_escrow_ledger_account ON finance.escrow_ledger (tenant_id, account_id, created_at);

CREATE TABLE finance.revenue_record (
    id                  BIGINT PRIMARY KEY,
    tenant_id           BIGINT         NOT NULL,
    consumption_id      BIGINT         NOT NULL,
    student_id          BIGINT         NOT NULL,
    recognized_amount   DECIMAL(12,2)  NOT NULL,
    recognized_at       TIMESTAMP      NOT NULL DEFAULT NOW(),
    accounting_period   VARCHAR(8)     NOT NULL,
    idempotent_key      VARCHAR(128)   NOT NULL,
    created_at          TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP      NOT NULL DEFAULT NOW(),
    created_by          BIGINT,
    updated_by          BIGINT,
    deleted             SMALLINT       NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, idempotent_key),
    UNIQUE (tenant_id, consumption_id)
);

CREATE TABLE finance.refund_policy (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT         NOT NULL,
    policy_name     VARCHAR(64)    NOT NULL,
    policy_type     VARCHAR(16)    NOT NULL,
    rules_json      JSONB          NOT NULL,
    course_id       BIGINT,
    effective_from  DATE           NOT NULL DEFAULT CURRENT_DATE,
    status          SMALLINT       NOT NULL DEFAULT 1,
    created_at      TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP      NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT       NOT NULL DEFAULT 0
);

CREATE TABLE finance.refund_request (
    id                      BIGINT PRIMARY KEY,
    tenant_id               BIGINT         NOT NULL,
    refund_no               VARCHAR(32)    NOT NULL,
    student_id              BIGINT         NOT NULL,
    order_id                BIGINT         NOT NULL,
    apply_amount            DECIMAL(12,2)  NOT NULL,
    calculated_amount       DECIMAL(12,2)  NOT NULL,
    approved_amount         DECIMAL(12,2),
    calculation_detail      JSONB,
    status                  VARCHAR(16)    NOT NULL DEFAULT 'PENDING',
    workflow_instance_id    VARCHAR(64),
    applied_at              TIMESTAMP      NOT NULL DEFAULT NOW(),
    approved_at             TIMESTAMP,
    created_at              TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP      NOT NULL DEFAULT NOW(),
    created_by              BIGINT,
    updated_by              BIGINT,
    deleted                 SMALLINT       NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, refund_no)
);

CREATE INDEX idx_refund_student ON finance.refund_request (tenant_id, student_id, status);
