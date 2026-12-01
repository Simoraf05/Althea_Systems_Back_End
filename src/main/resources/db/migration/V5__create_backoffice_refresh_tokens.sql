CREATE TABLE backoffice_refresh_tokens (
    token_hash VARCHAR(64) PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES backoffice_users (id) ON DELETE CASCADE,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    created_by VARCHAR(254) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    updated_by VARCHAR(254) NOT NULL
);

CREATE INDEX backoffice_refresh_tokens_user_id_idx ON backoffice_refresh_tokens (user_id);

CREATE TRIGGER backoffice_refresh_tokens_audit
    BEFORE INSERT OR UPDATE ON backoffice_refresh_tokens
    FOR EACH ROW EXECUTE FUNCTION set_row_audit_fields();
