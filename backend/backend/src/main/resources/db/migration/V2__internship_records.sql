DO $$
BEGIN
    IF to_regclass('public.internship_applications') IS NOT NULL THEN
        CREATE TABLE IF NOT EXISTS internship_records (
            id BIGSERIAL PRIMARY KEY,
            application_id BIGINT NOT NULL UNIQUE,
            status VARCHAR(50) NOT NULL,
            student_information TEXT,
            academic_supervisor VARCHAR(255),
            director_validation TEXT,
            jury_president VARCHAR(255),
            jury_reporter VARCHAR(255),
            defense_date DATE,
            defense_location VARCHAR(255),
            final_decision TEXT,
            created_at TIMESTAMP NOT NULL,
            updated_at TIMESTAMP,
            CONSTRAINT fk_internship_record_application FOREIGN KEY (application_id)
                REFERENCES internship_applications(id) ON DELETE CASCADE
        );
        CREATE INDEX IF NOT EXISTS idx_internship_records_status ON internship_records(status);
    END IF;
END $$;
