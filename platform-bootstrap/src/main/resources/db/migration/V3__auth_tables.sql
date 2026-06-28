-- V3: auth Schema 表结构

CREATE TABLE auth.sys_user (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    username        VARCHAR(64)  NOT NULL,
    password_hash   VARCHAR(128) NOT NULL,
    real_name       VARCHAR(64),
    mobile          VARCHAR(20),
    email           VARCHAR(128),
    campus_id       BIGINT,
    dept_id         BIGINT,
    status          SMALLINT     NOT NULL DEFAULT 1,
    last_login_at   TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, username)
);

CREATE TABLE auth.sys_role (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    role_code       VARCHAR(64)  NOT NULL,
    role_name       VARCHAR(64)  NOT NULL,
    data_scope      VARCHAR(16)  NOT NULL DEFAULT 'SELF',
    sort_order      INT          NOT NULL DEFAULT 0,
    status          SMALLINT     NOT NULL DEFAULT 1,
    remark          VARCHAR(256),
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, role_code)
);

CREATE TABLE auth.sys_permission (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL DEFAULT 0,
    perm_code       VARCHAR(128) NOT NULL,
    perm_name       VARCHAR(64)  NOT NULL,
    perm_type       VARCHAR(16)  NOT NULL DEFAULT 'API',
    parent_id       BIGINT       DEFAULT 0,
    path            VARCHAR(256),
    icon            VARCHAR(64),
    sort_order      INT          NOT NULL DEFAULT 0,
    status          SMALLINT     NOT NULL DEFAULT 1,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, perm_code)
);

CREATE TABLE auth.sys_user_role (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    user_id         BIGINT       NOT NULL,
    role_id         BIGINT       NOT NULL,
    UNIQUE (tenant_id, user_id, role_id)
);

CREATE TABLE auth.sys_role_permission (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    role_id         BIGINT       NOT NULL,
    permission_id   BIGINT       NOT NULL,
    UNIQUE (tenant_id, role_id, permission_id)
);

CREATE TABLE auth.sys_dept (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    parent_id       BIGINT       NOT NULL DEFAULT 0,
    campus_id       BIGINT,
    dept_name       VARCHAR(64)  NOT NULL,
    dept_path       VARCHAR(512) NOT NULL DEFAULT '0',
    sort_order      INT          NOT NULL DEFAULT 0,
    status          SMALLINT     NOT NULL DEFAULT 1,
    leader_name     VARCHAR(64),
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE INDEX idx_sys_user_tenant ON auth.sys_user (tenant_id, status);
CREATE INDEX idx_sys_dept_tenant ON auth.sys_dept (tenant_id, parent_id);
