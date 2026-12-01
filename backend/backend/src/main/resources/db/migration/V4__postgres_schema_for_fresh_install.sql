-- Fresh-install bridge. Existing installations keep their tables and constraints.
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS students (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    university VARCHAR(255),
    specialization VARCHAR(255),
    study_level VARCHAR(255),
    phone VARCHAR(255),
    cv_url VARCHAR(255),
    linkedin_url VARCHAR(255),
    github_url VARCHAR(255),
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS companies (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    company_name VARCHAR(255) NOT NULL,
    industry VARCHAR(255),
    description TEXT,
    website VARCHAR(255),
    address VARCHAR(255),
    phone VARCHAR(255),
    logo_url VARCHAR(255),
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_companies_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS internship_offers (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    domain VARCHAR(255),
    location VARCHAR(255) NOT NULL,
    internship_type VARCHAR(255),
    duration VARCHAR(255),
    start_date DATE,
    application_deadline DATE,
    required_skills TEXT,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT fk_offers_company FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS internship_applications (
    id BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL,
    offer_id BIGINT NOT NULL,
    cover_letter TEXT,
    cv_url VARCHAR(255),
    status VARCHAR(30) NOT NULL,
    applied_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_applications_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_applications_offer FOREIGN KEY (offer_id) REFERENCES internship_offers(id) ON DELETE CASCADE,
    CONSTRAINT uk_internship_application_student_offer UNIQUE (student_id, offer_id)
);

CREATE TABLE IF NOT EXISTS notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    resource_url VARCHAR(255),
    read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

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

CREATE INDEX IF NOT EXISTS idx_users_role_enabled ON users(role, enabled);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_internship_offers_published_deadline ON internship_offers(published, application_deadline);
CREATE INDEX IF NOT EXISTS idx_internship_offers_company ON internship_offers(company_id);
CREATE INDEX IF NOT EXISTS idx_internship_applications_student ON internship_applications(student_id);
CREATE INDEX IF NOT EXISTS idx_internship_applications_offer ON internship_applications(offer_id);
CREATE INDEX IF NOT EXISTS idx_internship_applications_status ON internship_applications(status);
CREATE INDEX IF NOT EXISTS idx_notifications_user_read_created ON notifications(user_id, read, created_at);
CREATE INDEX IF NOT EXISTS idx_email_otps_expiration ON email_otps(expires_at);
CREATE INDEX IF NOT EXISTS idx_internship_records_status ON internship_records(status);
