ALTER TABLE students
    ADD COLUMN IF NOT EXISTS profile_status VARCHAR(30) NOT NULL DEFAULT 'PENDING_COMPLETION';

CREATE TABLE student_invites (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    institutional_id VARCHAR(100) NOT NULL,
    class_id BIGINT NOT NULL REFERENCES academic_classes(id) ON DELETE RESTRICT,
    invited_by BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    invite_token_hash VARCHAR(64) NOT NULL UNIQUE,
    otp_hash VARCHAR(64),
    otp_expires_at TIMESTAMPTZ,
    otp_verified BOOLEAN NOT NULL DEFAULT FALSE,
    used BOOLEAN NOT NULL DEFAULT FALSE,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_student_invites_token_hash ON student_invites(invite_token_hash);
CREATE INDEX idx_student_invites_email ON student_invites(email);