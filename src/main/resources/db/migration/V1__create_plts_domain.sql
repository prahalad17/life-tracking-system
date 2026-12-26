CREATE TABLE user_preferences
(
    id         UUID PRIMARY KEY,
    user_id    UUID        NOT NULL UNIQUE,
    time_zone  VARCHAR(80) NOT NULL,
    version    BIGINT      NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    record_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE mood
(
    id            UUID PRIMARY KEY,
    code          VARCHAR(40)  NOT NULL UNIQUE,
    name          VARCHAR(80)  NOT NULL,
    icon          VARCHAR(120),
    display_order INTEGER      NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    version       BIGINT       NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by    VARCHAR(255),
    updated_by    VARCHAR(255),
    record_status VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE day_entry
(
    id            UUID PRIMARY KEY,
    user_id       UUID        NOT NULL,
    entry_date    DATE        NOT NULL,
    mood_id       UUID,
    daily_summary VARCHAR(2000),
    version       BIGINT      NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by    VARCHAR(255),
    updated_by    VARCHAR(255),
    record_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uk_day_entry_user_date UNIQUE (user_id, entry_date),
    CONSTRAINT fk_day_entry_mood FOREIGN KEY (mood_id) REFERENCES mood (id)
);
CREATE TABLE journal_entry
(
    id             UUID PRIMARY KEY,
    user_id        UUID        NOT NULL,
    day_entry_id   UUID,
    entry_type     VARCHAR(20) NOT NULL,
    title          VARCHAR(200) NOT NULL,
    content        JSONB       NOT NULL,
    content_format VARCHAR(40) NOT NULL DEFAULT 'tiptap-json-v1',
    version        BIGINT      NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by     VARCHAR(255),
    updated_by     VARCHAR(255),
    record_status  VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT fk_journal_entry_day FOREIGN KEY (day_entry_id) REFERENCES day_entry (id),
    CONSTRAINT chk_journal_day_relationship CHECK
        ((entry_type = 'DAILY' AND day_entry_id IS NOT NULL) OR (entry_type = 'GENERAL' AND day_entry_id IS NULL))
);
CREATE INDEX idx_journal_user_created ON journal_entry (user_id, created_at DESC);
CREATE INDEX idx_journal_user_day ON journal_entry (user_id, day_entry_id);

CREATE TABLE life_pillar
(
    id            UUID PRIMARY KEY,
    user_id       UUID         NOT NULL,
    code          VARCHAR(50)  NOT NULL,
    name          VARCHAR(100) NOT NULL,
    description   VARCHAR(1000),
    icon          VARCHAR(120),
    display_order INTEGER      NOT NULL DEFAULT 0,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    version       BIGINT       NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by    VARCHAR(255),
    updated_by    VARCHAR(255),
    record_status VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uk_life_pillar_user_code UNIQUE (user_id, code)
);
CREATE INDEX idx_life_pillar_user_order ON life_pillar (user_id, display_order);

CREATE TABLE pillar_metric_definition
(
    id            UUID PRIMARY KEY,
    user_id       UUID         NOT NULL,
    pillar_id     UUID         NOT NULL,
    name          VARCHAR(120) NOT NULL,
    description   VARCHAR(1000),
    unit          VARCHAR(40),
    data_type     VARCHAR(20)  NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    display_order INTEGER      NOT NULL DEFAULT 0,
    version       BIGINT       NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by    VARCHAR(255),
    updated_by    VARCHAR(255),
    record_status VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT fk_metric_pillar FOREIGN KEY (pillar_id) REFERENCES life_pillar (id),
    CONSTRAINT uk_metric_pillar_name UNIQUE (pillar_id, name),
    CONSTRAINT chk_metric_data_type CHECK (data_type IN ('INTEGER', 'DECIMAL'))
);
CREATE INDEX idx_metric_user_pillar ON pillar_metric_definition (user_id, pillar_id, display_order);

CREATE TABLE pillar_metric_entry
(
    id            UUID PRIMARY KEY,
    user_id       UUID           NOT NULL,
    metric_id     UUID           NOT NULL,
    metric_value  NUMERIC(24, 8) NOT NULL,
    recorded_at   TIMESTAMPTZ    NOT NULL,
    notes         VARCHAR(2000),
    version       BIGINT         NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by    VARCHAR(255),
    updated_by    VARCHAR(255),
    record_status VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT fk_metric_entry_metric FOREIGN KEY (metric_id) REFERENCES pillar_metric_definition (id)
);
CREATE INDEX idx_metric_entry_user_metric_date ON pillar_metric_entry (user_id, metric_id, record_status, recorded_at DESC);

CREATE TABLE ems_action_contribution
(
    id                  UUID PRIMARY KEY,
    user_id             UUID           NOT NULL,
    source_system       VARCHAR(20)    NOT NULL DEFAULT 'EMS',
    source_action_id    VARCHAR(100)   NOT NULL,
    source_event_id     VARCHAR(150),
    source_version      BIGINT,
    execution_status    VARCHAR(40)    NOT NULL,
    completed_at        TIMESTAMPTZ,
    source_updated_at   TIMESTAMPTZ,
    action_score        NUMERIC(24, 8),
    pillar_code         VARCHAR(50),
    day_entry_id        UUID,
    eligible            BOOLEAN        NOT NULL DEFAULT FALSE,
    version             BIGINT         NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by          VARCHAR(255),
    updated_by          VARCHAR(255),
    record_status       VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uk_ems_action_reference UNIQUE (source_system, source_action_id),
    CONSTRAINT fk_ems_contribution_day FOREIGN KEY (day_entry_id) REFERENCES day_entry (id),
    CONSTRAINT chk_ems_execution_status CHECK (execution_status IN ('IN_PROGRESS', 'PARTIALLY_COMPLETED', 'COMPLETED', 'AVOIDED', 'DELETED'))
);
CREATE INDEX idx_ems_contribution_user_day ON ems_action_contribution (user_id, day_entry_id, eligible);
CREATE INDEX idx_ems_contribution_user_completed ON ems_action_contribution (user_id, completed_at);
CREATE INDEX idx_ems_contribution_user_pillar ON ems_action_contribution (user_id, pillar_code, completed_at);

INSERT INTO mood (id, code, name, icon, display_order) VALUES
('10000000-0000-0000-0000-000000000001', 'HAPPY', 'Happy', NULL, 1),
('10000000-0000-0000-0000-000000000002', 'EXCITED', 'Excited', NULL, 2),
('10000000-0000-0000-0000-000000000003', 'CALM', 'Calm', NULL, 3),
('10000000-0000-0000-0000-000000000004', 'NEUTRAL', 'Neutral', NULL, 4),
('10000000-0000-0000-0000-000000000005', 'SAD', 'Sad', NULL, 5),
('10000000-0000-0000-0000-000000000006', 'STRESSED', 'Stressed', NULL, 6),
('10000000-0000-0000-0000-000000000007', 'ANXIOUS', 'Anxious', NULL, 7),
('10000000-0000-0000-0000-000000000008', 'FRUSTRATED', 'Frustrated', NULL, 8);
