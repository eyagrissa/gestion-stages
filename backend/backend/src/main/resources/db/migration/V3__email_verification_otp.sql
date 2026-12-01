DO $$
BEGIN
    IF to_regclass('public.users') IS NOT NULL THEN
        ALTER TABLE users ADD COLUMN IF NOT EXISTS email_verified BOOLEAN;

        -- Preserve historical accounts: they were already operational before email OTP existed.
        UPDATE users SET email_verified = TRUE WHERE email_verified IS NULL;
        ALTER TABLE users ALTER COLUMN email_verified SET DEFAULT FALSE;
        ALTER TABLE users ALTER COLUMN email_verified SET NOT NULL;

        CREATE TABLE IF NOT EXISTS email_otps (
            id BIGSERIAL PRIMARY KEY,
            user_id BIGINT NOT NULL UNIQUE,
            code_hash VARCHAR(64) NOT NULL,
            created_at TIMESTAMP NOT NULL,
            expires_at TIMESTAMP NOT NULL,
            resend_available_at TIMESTAMP NOT NULL,
            attempts INTEGER NOT NULL DEFAULT 0,
            used BOOLEAN NOT NULL DEFAULT FALSE,
            CONSTRAINT fk_email_otps_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
        );

        CREATE INDEX IF NOT EXISTS idx_email_otps_expiration ON email_otps(expires_at);
    END IF;
END $$;
