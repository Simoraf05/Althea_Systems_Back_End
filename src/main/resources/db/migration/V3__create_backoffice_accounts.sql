CREATE TABLE backoffice_users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    public_id UUID NOT NULL DEFAULT gen_random_uuid() UNIQUE,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT backoffice_users_email_normalized CHECK (email = lower(btrim(email))),
    CONSTRAINT backoffice_users_email_unique UNIQUE (email)
);

CREATE TABLE roles (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(64) NOT NULL UNIQUE
);

CREATE TABLE backoffice_user_roles (
    user_id BIGINT NOT NULL REFERENCES backoffice_users (id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles (id),
    PRIMARY KEY (user_id, role_id)
);

CREATE INDEX backoffice_user_roles_role_id_idx ON backoffice_user_roles (role_id);

INSERT INTO roles (name) VALUES ('ADMIN'), ('CATALOG_MANAGER');
