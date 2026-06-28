-- V2: admin Schema 表结构

CREATE TABLE admin.tenant (
    id              BIGINT PRIMARY KEY,
    tenant_code     VARCHAR(32)  NOT NULL UNIQUE,
    tenant_name     VARCHAR(128) NOT NULL,
    isolation_level VARCHAR(16)  NOT NULL DEFAULT 'SHARED_SCHEMA',
    status          SMALLINT     NOT NULL DEFAULT 1,
    license_expire_at TIMESTAMP,
    config_json     JSONB,
    tenant_id       BIGINT       NOT NULL DEFAULT 0,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE TABLE admin.campus (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    campus_code     VARCHAR(32)  NOT NULL,
    campus_name     VARCHAR(128) NOT NULL,
    address         VARCHAR(256),
    status          SMALLINT     NOT NULL DEFAULT 1,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, campus_code)
);

CREATE TABLE admin.sys_dict (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL DEFAULT 0,
    dict_code       VARCHAR(64)  NOT NULL,
    dict_name       VARCHAR(128) NOT NULL,
    status          SMALLINT     NOT NULL DEFAULT 1,
    remark          VARCHAR(256),
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, dict_code)
);

CREATE TABLE admin.sys_dict_item (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL DEFAULT 0,
    dict_id         BIGINT       NOT NULL,
    item_value      VARCHAR(64)  NOT NULL,
    item_label      VARCHAR(128) NOT NULL,
    sort_order      INT          NOT NULL DEFAULT 0,
    status          SMALLINT     NOT NULL DEFAULT 1,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE TABLE admin.sys_config (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL DEFAULT 0,
    config_key      VARCHAR(64)  NOT NULL,
    config_value    TEXT,
    scope           VARCHAR(16)  NOT NULL DEFAULT 'TENANT',
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, config_key)
);

CREATE TABLE admin.compliance_rule (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    rule_type       VARCHAR(32)  NOT NULL,
    rule_content    JSONB        NOT NULL,
    enabled         BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE TABLE admin.audit_log (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT,
    operator_id     BIGINT,
    operator_name   VARCHAR(64),
    module          VARCHAR(32)  NOT NULL,
    action          VARCHAR(64)  NOT NULL,
    target_type     VARCHAR(32),
    target_id       VARCHAR(64),
    before_data     TEXT,
    after_data      TEXT,
    ip_address      VARCHAR(45),
    user_agent      VARCHAR(256),
    trace_id        VARCHAR(64),
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE INDEX idx_audit_log_tenant_time ON admin.audit_log (tenant_id, created_at DESC);
