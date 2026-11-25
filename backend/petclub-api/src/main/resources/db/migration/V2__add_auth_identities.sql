
-- ==========================================
-- V2: Add authentication identities
-- ==========================================

-- Google-authenticated users do not need a password.
-- Keep this column for possible future authentication methods.
ALTER TABLE users
    ALTER COLUMN password_hash DROP NOT NULL;

-- External authentication identities
CREATE TABLE auth_identities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,

    provider VARCHAR(30) NOT NULL,
    provider_subject VARCHAR(255) NOT NULL,

    provider_email VARCHAR(255),
    provider_email_verified BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_auth_identities_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT uk_auth_provider_subject
        UNIQUE (provider, provider_subject)
);

-- Efficiently find all authentication methods for a user.
CREATE INDEX idx_auth_identities_user_id
    ON auth_identities(user_id);
