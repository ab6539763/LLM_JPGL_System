-- V12: career Schema 表结构

CREATE TABLE career.company (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    company_name    VARCHAR(128) NOT NULL,
    industry        VARCHAR(64),
    contact_person  VARCHAR(64),
    contact_phone   VARCHAR(20),
    status          SMALLINT     NOT NULL DEFAULT 1,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, company_name)
);

CREATE TABLE career.job_posting (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    company_id      BIGINT       NOT NULL,
    job_title       VARCHAR(128) NOT NULL,
    job_description TEXT,
    location        VARCHAR(128),
    employment_type VARCHAR(16)  NOT NULL DEFAULT 'FULL_TIME',
    status          VARCHAR(16)  NOT NULL DEFAULT 'OPEN',
    published_at    TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE INDEX idx_job_posting_tenant_status ON career.job_posting (tenant_id, status);

CREATE TABLE career.job_application (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    student_id      BIGINT       NOT NULL,
    job_id          BIGINT       NOT NULL,
    status          VARCHAR(16)  NOT NULL DEFAULT 'APPLIED',
    applied_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    remark          VARCHAR(256),
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, student_id, job_id)
);

CREATE INDEX idx_job_application_student ON career.job_application (tenant_id, student_id);

CREATE TABLE career.employment_record (
    id                      BIGINT PRIMARY KEY,
    tenant_id               BIGINT       NOT NULL,
    student_id              BIGINT       NOT NULL,
    company_name            VARCHAR(128) NOT NULL,
    position                VARCHAR(64)  NOT NULL,
    employment_type         VARCHAR(16)  NOT NULL DEFAULT 'FULL_TIME',
    employed_at             DATE         NOT NULL,
    verified                BOOLEAN      NOT NULL DEFAULT FALSE,
    verification_method     VARCHAR(32),
    created_at              TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by              BIGINT,
    updated_by              BIGINT,
    deleted                 SMALLINT     NOT NULL DEFAULT 0
);

CREATE INDEX idx_employment_student ON career.employment_record (tenant_id, student_id);

CREATE TABLE career.employment_statistics (
    id                  BIGINT PRIMARY KEY,
    tenant_id           BIGINT         NOT NULL,
    stat_period         VARCHAR(16)    NOT NULL,
    stat_scope          JSONB,
    total_graduated     INT            NOT NULL DEFAULT 0,
    total_employed      INT            NOT NULL DEFAULT 0,
    employment_rate     DECIMAL(5,4)   NOT NULL DEFAULT 0,
    stat_definition     TEXT,
    disclaimer          TEXT,
    generated_at        TIMESTAMP      NOT NULL DEFAULT NOW(),
    created_at          TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP      NOT NULL DEFAULT NOW(),
    created_by          BIGINT,
    updated_by          BIGINT,
    deleted             SMALLINT       NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, stat_period)
);
