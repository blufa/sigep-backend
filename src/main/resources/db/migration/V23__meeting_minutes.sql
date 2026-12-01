CREATE TABLE IF NOT EXISTS meeting_minutes (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    numero VARCHAR(50) NOT NULL,
    date DATE NOT NULL,
    debut TIME NOT NULL,
    fin TIME,
    objet VARCHAR(300) NOT NULL,
    lieu VARCHAR(200),
    president VARCHAR(200),
    secretaire VARCHAR(200),
    divers TEXT,
    signature_secretaire TEXT,
    signature_president TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_meeting_minutes_tenant ON meeting_minutes (tenant_id);

CREATE TABLE IF NOT EXISTS meeting_minutes_presents (
    minutes_id BIGINT NOT NULL REFERENCES meeting_minutes (id) ON DELETE CASCADE,
    list_index INT NOT NULL,
    name VARCHAR(200) NOT NULL,
    PRIMARY KEY (minutes_id, list_index)
);

CREATE TABLE IF NOT EXISTS meeting_minutes_absents (
    minutes_id BIGINT NOT NULL REFERENCES meeting_minutes (id) ON DELETE CASCADE,
    list_index INT NOT NULL,
    name VARCHAR(200) NOT NULL,
    PRIMARY KEY (minutes_id, list_index)
);

CREATE TABLE IF NOT EXISTS meeting_minutes_points (
    minutes_id BIGINT NOT NULL REFERENCES meeting_minutes (id) ON DELETE CASCADE,
    list_index INT NOT NULL,
    titre VARCHAR(300) NOT NULL,
    discussion TEXT,
    decision TEXT,
    PRIMARY KEY (minutes_id, list_index)
);
