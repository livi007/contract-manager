-- V1: Create obligations table
CREATE TABLE IF NOT EXISTS obligations (
    id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    contract_reference VARCHAR(255) NOT NULL,
    obligation_type    VARCHAR(100),
    description        TEXT,
    status             VARCHAR(50)  NOT NULL DEFAULT 'PENDING',
    deadline           DATE,
    version            INT          NOT NULL DEFAULT 1,
    metadata           JSONB        NOT NULL DEFAULT '{}',
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_obligations_status   ON obligations(status);
CREATE INDEX IF NOT EXISTS idx_obligations_deadline ON obligations(deadline);

COMMENT ON TABLE  obligations                  IS 'Stores current state of all contract obligations';
COMMENT ON COLUMN obligations.version          IS 'Optimistic locking — incremented on every update';
COMMENT ON COLUMN obligations.metadata         IS 'Extensible JSONB bag for AI-extracted custom fields';
