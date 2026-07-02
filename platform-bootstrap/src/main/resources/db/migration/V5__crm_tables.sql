-- V5: CRM Schema 表结构

CREATE TABLE crm.channel (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    channel_code    VARCHAR(32)  NOT NULL,
    channel_name    VARCHAR(64)  NOT NULL,
    cost_model      VARCHAR(16)  NOT NULL DEFAULT 'FIXED',
    unit_cost       DECIMAL(12,2) DEFAULT 0,
    status          SMALLINT     NOT NULL DEFAULT 1,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, channel_code)
);

CREATE TABLE crm.channel_cost (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    channel_id      BIGINT       NOT NULL,
    cost_date       DATE         NOT NULL,
    amount          DECIMAL(12,2) NOT NULL,
    impression_count INT         DEFAULT 0,
    click_count     INT          DEFAULT 0,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE TABLE crm.lead (
    id                  BIGINT PRIMARY KEY,
    tenant_id           BIGINT       NOT NULL,
    lead_no             VARCHAR(32)  NOT NULL,
    channel_id          BIGINT,
    name                VARCHAR(64)  NOT NULL,
    mobile              VARCHAR(20)  NOT NULL,
    mobile_hash         VARCHAR(64)  NOT NULL,
    intended_course_id  BIGINT,
    owner_id            BIGINT,
    pool_type           VARCHAR(16)  NOT NULL DEFAULT 'PUBLIC',
    status              VARCHAR(16)  NOT NULL DEFAULT 'NEW',
    last_follow_at      TIMESTAMP,
    next_follow_at      TIMESTAMP,
    recycle_at          TIMESTAMP,
    utm_source          VARCHAR(64),
    utm_campaign        VARCHAR(64),
    duplicate_of        BIGINT,
    created_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by          BIGINT,
    updated_by          BIGINT,
    deleted             SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, lead_no)
);

CREATE INDEX idx_lead_mobile_hash ON crm.lead (tenant_id, mobile_hash);
CREATE INDEX idx_lead_owner ON crm.lead (tenant_id, owner_id, status);
CREATE INDEX idx_lead_pool_recycle ON crm.lead (tenant_id, pool_type, recycle_at);

CREATE TABLE crm.follow_record (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    lead_id         BIGINT       NOT NULL,
    follow_type     VARCHAR(16)  NOT NULL,
    content         TEXT         NOT NULL,
    next_action     VARCHAR(128),
    follower_id     BIGINT       NOT NULL,
    next_follow_at  TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE TABLE crm.customer (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    lead_id         BIGINT,
    name            VARCHAR(64)  NOT NULL,
    mobile          VARCHAR(20)  NOT NULL,
    tags            JSONB,
    profile         JSONB,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE TABLE crm.opportunity (
    id                  BIGINT PRIMARY KEY,
    tenant_id           BIGINT       NOT NULL,
    customer_id         BIGINT       NOT NULL,
    lead_id             BIGINT,
    stage               VARCHAR(16)  NOT NULL DEFAULT 'S1',
    expected_amount     DECIMAL(12,2),
    course_id           BIGINT,
    course_name         VARCHAR(128),
    owner_id            BIGINT       NOT NULL,
    win_probability     INT          DEFAULT 10,
    expected_close_date DATE,
    status              VARCHAR(16)  NOT NULL DEFAULT 'OPEN',
    created_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by          BIGINT,
    updated_by          BIGINT,
    deleted             SMALLINT     NOT NULL DEFAULT 0
);

CREATE TABLE crm.enrollment_order (
    id                  BIGINT PRIMARY KEY,
    tenant_id           BIGINT       NOT NULL,
    order_no            VARCHAR(32)  NOT NULL,
    opportunity_id      BIGINT,
    customer_id         BIGINT       NOT NULL,
    lead_id             BIGINT,
    course_id           BIGINT,
    course_name         VARCHAR(128),
    original_price      DECIMAL(12,2) NOT NULL,
    discount_amount     DECIMAL(12,2) NOT NULL DEFAULT 0,
    payable_amount      DECIMAL(12,2) NOT NULL,
    discount_approval_id VARCHAR(64),
    contract_id         BIGINT,
    status              VARCHAR(16)  NOT NULL DEFAULT 'DRAFT',
    paid_at             TIMESTAMP,
    created_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by          BIGINT,
    updated_by          BIGINT,
    deleted             SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, order_no)
);

CREATE TABLE crm.contract (
    id                  BIGINT PRIMARY KEY,
    tenant_id           BIGINT       NOT NULL,
    contract_no         VARCHAR(32)  NOT NULL,
    enrollment_order_id BIGINT,
    template_id         BIGINT,
    content_snapshot    TEXT,
    signed_at           TIMESTAMP,
    cooling_off_end_at  TIMESTAMP,
    e_sign_ref          VARCHAR(128),
    status              VARCHAR(16)  NOT NULL DEFAULT 'DRAFT',
    created_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by          BIGINT,
    updated_by          BIGINT,
    deleted             SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, contract_no)
);

CREATE TABLE crm.scrm_touchpoint (
    id                  BIGINT PRIMARY KEY,
    tenant_id           BIGINT       NOT NULL,
    lead_id             BIGINT,
    customer_id         BIGINT,
    touch_type          VARCHAR(16)  NOT NULL,
    content             TEXT,
    external_user_id    VARCHAR(128),
    operator_id         BIGINT,
    created_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by          BIGINT,
    updated_by          BIGINT,
    deleted             SMALLINT     NOT NULL DEFAULT 0
);
