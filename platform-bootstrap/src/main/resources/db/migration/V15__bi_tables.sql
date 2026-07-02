-- V15: bi Schema 表结构

CREATE TABLE bi.metric_definition (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT,
    metric_code     VARCHAR(32)  NOT NULL,
    metric_name     VARCHAR(64)  NOT NULL,
    formula         TEXT,
    dimensions      JSONB,
    status          SMALLINT     NOT NULL DEFAULT 1,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX uk_metric_def_tenant_code ON bi.metric_definition (tenant_id, metric_code) WHERE deleted = 0;

CREATE TABLE bi.metric_snapshot (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT         NOT NULL,
    metric_code     VARCHAR(32)    NOT NULL,
    dimension_key   VARCHAR(128)   NOT NULL DEFAULT 'tenant:all',
    metric_value    DECIMAL(18,4)  NOT NULL,
    snapshot_date   DATE           NOT NULL,
    extra_json      JSONB,
    created_at      TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP      NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT       NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, metric_code, dimension_key, snapshot_date)
);

CREATE INDEX idx_metric_snapshot_lookup ON bi.metric_snapshot (tenant_id, metric_code, snapshot_date);

CREATE TABLE bi.event_fact (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT         NOT NULL,
    event_id        VARCHAR(64)    NOT NULL,
    event_type      VARCHAR(64)    NOT NULL,
    event_time      TIMESTAMP      NOT NULL,
    source          VARCHAR(64),
    trace_id        VARCHAR(64),
    biz_ref_type    VARCHAR(32),
    biz_ref_id      BIGINT,
    amount          DECIMAL(18,4),
    payload         JSONB          NOT NULL,
    idempotent_key  VARCHAR(128)   NOT NULL,
    created_at      TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP      NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT       NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, idempotent_key)
);

CREATE INDEX idx_event_fact_tenant_type_time ON bi.event_fact (tenant_id, event_type, event_time);
