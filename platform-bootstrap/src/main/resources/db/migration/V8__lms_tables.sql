-- V8: lms Schema 表结构

CREATE TABLE lms.course (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    course_code     VARCHAR(32)  NOT NULL,
    course_name     VARCHAR(128) NOT NULL,
    course_type     VARCHAR(16)  NOT NULL DEFAULT 'OFFLINE',
    total_lessons   INT          NOT NULL DEFAULT 0,
    total_hours     DECIMAL(8,2) NOT NULL DEFAULT 0,
    price           DECIMAL(12,2),
    category        VARCHAR(32),
    status          SMALLINT     NOT NULL DEFAULT 1,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, course_code)
);

CREATE TABLE lms.course_module (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    course_id       BIGINT       NOT NULL,
    module_name     VARCHAR(128) NOT NULL,
    sort_order      INT          NOT NULL DEFAULT 0,
    knowledge_points JSONB,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE TABLE lms.training_class (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    class_code      VARCHAR(32)  NOT NULL,
    class_name      VARCHAR(128) NOT NULL,
    course_id       BIGINT       NOT NULL,
    teacher_id      BIGINT,
    campus_id       BIGINT,
    max_students    INT          NOT NULL DEFAULT 30,
    current_students INT         NOT NULL DEFAULT 0,
    start_date      DATE,
    end_date        DATE,
    status          VARCHAR(16)  NOT NULL DEFAULT 'PLANNING',
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, class_code)
);

CREATE TABLE lms.classroom (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    room_name       VARCHAR(64)  NOT NULL,
    capacity        INT          NOT NULL DEFAULT 30,
    campus_id       BIGINT,
    status          SMALLINT     NOT NULL DEFAULT 1,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE TABLE lms.schedule (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    class_id        BIGINT       NOT NULL,
    lesson_index    INT          NOT NULL,
    teacher_id      BIGINT,
    classroom_id    BIGINT,
    start_time      TIMESTAMP    NOT NULL,
    end_time        TIMESTAMP    NOT NULL,
    lesson_hours    DECIMAL(4,2) NOT NULL DEFAULT 2,
    status          VARCHAR(16)  NOT NULL DEFAULT 'SCHEDULED',
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, class_id, lesson_index)
);

CREATE INDEX idx_schedule_teacher_time ON lms.schedule (tenant_id, teacher_id, start_time, end_time);
CREATE INDEX idx_schedule_classroom_time ON lms.schedule (tenant_id, classroom_id, start_time, end_time);

CREATE TABLE lms.attendance (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    schedule_id     BIGINT       NOT NULL,
    student_id      BIGINT       NOT NULL,
    status          VARCHAR(16)  NOT NULL,
    check_in_at     TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, schedule_id, student_id)
);

CREATE TABLE lms.lesson_consumption (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    student_id      BIGINT       NOT NULL,
    schedule_id     BIGINT       NOT NULL,
    class_id        BIGINT       NOT NULL,
    lesson_index    INT           NOT NULL,
    consumed_hours  DECIMAL(4,2)  NOT NULL,
    consumed_amount DECIMAL(12,2) NOT NULL,
    finance_synced  BOOLEAN       NOT NULL DEFAULT FALSE,
    idempotent_key  VARCHAR(64)   NOT NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (idempotent_key)
);

CREATE TABLE lms.assignment (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    class_id        BIGINT       NOT NULL,
    title           VARCHAR(128) NOT NULL,
    description     TEXT,
    due_at          TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE TABLE lms.assignment_submission (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    assignment_id   BIGINT       NOT NULL,
    student_id      BIGINT       NOT NULL,
    content         TEXT,
    submitted_at    TIMESTAMP    NOT NULL DEFAULT NOW(),
    score           DECIMAL(5,2),
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, assignment_id, student_id)
);

CREATE TABLE lms.exam (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    class_id        BIGINT       NOT NULL,
    exam_name       VARCHAR(128) NOT NULL,
    total_score     DECIMAL(5,2) NOT NULL DEFAULT 100,
    pass_score      DECIMAL(5,2) NOT NULL DEFAULT 60,
    exam_at         TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

CREATE TABLE lms.exam_score (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL,
    exam_id         BIGINT       NOT NULL,
    student_id      BIGINT       NOT NULL,
    score           DECIMAL(5,2) NOT NULL,
    passed          BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, exam_id, student_id)
);
