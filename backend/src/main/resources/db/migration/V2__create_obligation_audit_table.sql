-- V2: Create obligation_audit (append-only audit trail)
CREATE TABLE IF NOT EXISTS obligation_audit (
    id               UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    obligation_id    UUID        NOT NULL REFERENCES obligations(id) ON DELETE CASCADE,
    user_id          UUID,                                   -- NULL for AI-generated changes
    change_timestamp TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    previous_value   JSONB,                                  -- Snapshot before change
    new_value        JSONB,                                  -- Snapshot after change
    change_reason    TEXT        NOT NULL,
    action_type      VARCHAR(20) NOT NULL                    -- INSERT | UPDATE | DELETE | ARCHIVE
        CHECK (action_type IN ('INSERT', 'UPDATE', 'DELETE', 'ARCHIVE')),
    is_ai_generated  BOOLEAN     NOT NULL DEFAULT FALSE
);

-- Optimised for "Get audit history for an obligation" sorted latest-first
CREATE INDEX IF NOT EXISTS idx_audit_obligation_id_ts
    ON obligation_audit(obligation_id, change_timestamp DESC);

CREATE INDEX IF NOT EXISTS idx_audit_timestamp
    ON obligation_audit(change_timestamp DESC);

COMMENT ON TABLE  obligation_audit                      IS 'Immutable, append-only audit log — no UPDATE/DELETE allowed';
COMMENT ON COLUMN obligation_audit.previous_value       IS 'Full JSONB snapshot of the obligation before the change';
COMMENT ON COLUMN obligation_audit.new_value            IS 'Full JSONB snapshot of the obligation after the change';
COMMENT ON COLUMN obligation_audit.is_ai_generated      IS 'TRUE when the change was made by the AI extraction service';
