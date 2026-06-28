-- V13: notification Schema 表结构

CREATE TABLE notification.message (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    receiver_id     BIGINT       NOT NULL,
    channel         VARCHAR(16)  NOT NULL DEFAULT 'IN_APP',
    title           VARCHAR(128) NOT NULL,
    content         TEXT         NOT NULL,
    read_status     SMALLINT     NOT NULL DEFAULT 0,
    biz_type        VARCHAR(32),
    biz_id          BIGINT,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE INDEX idx_message_receiver ON notification.message (tenant_id, receiver_id, read_status);

CREATE TABLE notification.todo (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    assignee_id     BIGINT       NOT NULL,
    todo_type       VARCHAR(32)  NOT NULL,
    title           VARCHAR(128) NOT NULL,
    biz_type        VARCHAR(32),
    biz_id          BIGINT,
    due_at          TIMESTAMP,
    status          VARCHAR(16)  NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE INDEX idx_todo_assignee ON notification.todo (tenant_id, assignee_id, status);
