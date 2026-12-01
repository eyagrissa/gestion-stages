-- Additive baseline; guarded for fresh databases before Hibernate update creates tables.
DO $$
BEGIN
    IF to_regclass('public.users') IS NOT NULL THEN
        CREATE INDEX IF NOT EXISTS idx_users_role_enabled ON users(role, enabled);
        CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
    END IF;
    IF to_regclass('public.internship_offers') IS NOT NULL THEN
        CREATE INDEX IF NOT EXISTS idx_internship_offers_published_deadline ON internship_offers(published, application_deadline);
        CREATE INDEX IF NOT EXISTS idx_internship_offers_company ON internship_offers(company_id);
    END IF;
    IF to_regclass('public.internship_applications') IS NOT NULL THEN
        CREATE INDEX IF NOT EXISTS idx_internship_applications_student ON internship_applications(student_id);
        CREATE INDEX IF NOT EXISTS idx_internship_applications_offer ON internship_applications(offer_id);
        CREATE INDEX IF NOT EXISTS idx_internship_applications_status ON internship_applications(status);
        IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'uk_internship_application_student_offer') THEN
            ALTER TABLE internship_applications ADD CONSTRAINT uk_internship_application_student_offer UNIQUE (student_id, offer_id);
        END IF;
    END IF;
    IF to_regclass('public.notifications') IS NOT NULL THEN
        CREATE INDEX IF NOT EXISTS idx_notifications_user_read_created ON notifications(user_id, read, created_at);
    END IF;
END $$;
