-- V7: student Schema 表结构

CREATE TABLE student.student (
    id                  BIGINT PRIMARY KEY,
    tenant_id           BIGINT       NOT NULL,
    student_no          VARCHAR(32)  NOT NULL,
    lead_id             BIGINT,
    customer_id         BIGINT,
    order_id            BIGINT,
    name                VARCHAR(64)  NOT NULL,
    mobile              VARCHAR(20)  NOT NULL,
    campus_id           BIGINT,
    course_id           BIGINT,
    course_name         VARCHAR(128),
    order_amount        DECIMAL(12,2),
    enrollment_status   VARCHAR(16)  NOT NULL DEFAULT 'ENROLLED',
    enrolled_at         TIMESTAMP    NOT NULL DEFAULT NOW(),
    completed_at        TIMESTAMP,
    created_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by          BIGINT,
    updated_by          BIGINT,
    deleted             SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, student_no),
    UNIQUE (tenant_id, order_id)
);

CREATE TABLE student.class_enrollment (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    student_id      BIGINT       NOT NULL,
    class_id        BIGINT       NOT NULL,
    enroll_status   VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE',
    joined_at       TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, student_id, class_id)
);

CREATE INDEX idx_student_tenant_status ON student.student (tenant_id, enrollment_status);
CREATE INDEX idx_class_enrollment_class ON student.class_enrollment (tenant_id, class_id);
