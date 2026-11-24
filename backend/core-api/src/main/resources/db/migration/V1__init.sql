
-- ============================================================
-- JOB MATCHING PLATFORM
-- Migration : V1__init.sql
-- Database  : PostgreSQL
-- ============================================================

-- ============================================================
-- 1. USERS AND CANDIDATE PROFILES
-- ============================================================

CREATE TABLE app_users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    role VARCHAR(30) NOT NULL DEFAULT 'CANDIDATE',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_user_role
        CHECK (role IN ('CANDIDATE', 'RECRUITER', 'ADMIN'))
);

CREATE UNIQUE INDEX idx_app_users_email
    ON app_users (LOWER(email));

CREATE TABLE candidate_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE,
    headline VARCHAR(255),
    location VARCHAR(255),
    professional_summary TEXT,
    years_of_experience NUMERIC(4,1),
    linkedin_url VARCHAR(500),
    portfolio_url VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_candidate_user
        FOREIGN KEY (user_id)
        REFERENCES app_users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_candidate_experience
        CHECK (years_of_experience IS NULL OR years_of_experience >= 0)
);

-- ============================================================
-- 2. CV DOCUMENTS
-- ============================================================

CREATE TABLE cv_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidate_profile_id UUID,
    original_filename VARCHAR(255) NOT NULL,
    storage_key VARCHAR(500) NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    checksum VARCHAR(128),
    anonymous_access_token_hash VARCHAR(255),
    status VARCHAR(30) NOT NULL DEFAULT 'UPLOADED',
    uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_cv_candidate
        FOREIGN KEY (candidate_profile_id)
        REFERENCES candidate_profiles(id)
        ON DELETE SET NULL,

    CONSTRAINT chk_cv_file_size
        CHECK (file_size > 0),

    CONSTRAINT chk_cv_status
        CHECK (status IN (
            'UPLOADED',
            'PROCESSING',
            'ANALYZED',
            'FAILED'
        ))
);

CREATE INDEX idx_cv_candidate
    ON cv_documents(candidate_profile_id);

CREATE INDEX idx_cv_uploaded_at
    ON cv_documents(uploaded_at);

-- ============================================================
-- 3. CV ANALYSES
-- ============================================================

CREATE TABLE cv_analyses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cv_document_id UUID NOT NULL,
    extracted_text TEXT,
    extracted_data JSONB,
    analysis_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    model_name VARCHAR(100),
    model_version VARCHAR(100),
    error_message TEXT,
    analyzed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_analysis_cv
        FOREIGN KEY (cv_document_id)
        REFERENCES cv_documents(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_analysis_status
        CHECK (analysis_status IN (
            'PENDING',
            'PROCESSING',
            'COMPLETED',
            'FAILED'
        ))
);

CREATE INDEX idx_cv_analyses_document
    ON cv_analyses(cv_document_id);

CREATE INDEX idx_cv_analyses_status
    ON cv_analyses(analysis_status);

-- ============================================================
-- 4. SKILLS REFERENTIAL
-- ============================================================

CREATE TABLE skills (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(150) NOT NULL,
    normalized_name VARCHAR(150) NOT NULL,
    category VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_skill_normalized_name
        UNIQUE (normalized_name)
);

CREATE TABLE candidate_skills (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidate_profile_id UUID NOT NULL,
    cv_analysis_id UUID NOT NULL,
    skill_id UUID NOT NULL,
    proficiency_level VARCHAR(30),
    confidence_score NUMERIC(5,2),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_candidate_skill_profile
        FOREIGN KEY (candidate_profile_id)
        REFERENCES candidate_profiles(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_candidate_skill_analysis
        FOREIGN KEY (cv_analysis_id)
        REFERENCES cv_analyses(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_candidate_skill_skill
        FOREIGN KEY (skill_id)
        REFERENCES skills(id),

    CONSTRAINT uq_candidate_analysis_skill
        UNIQUE (cv_analysis_id, skill_id),

    CONSTRAINT chk_skill_confidence
        CHECK (
            confidence_score IS NULL OR
            confidence_score BETWEEN 0 AND 100
        )
);

CREATE INDEX idx_candidate_skills_profile
    ON candidate_skills(candidate_profile_id);

-- ============================================================
-- 5. JOB OFFERS
-- ============================================================

CREATE TABLE job_offers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(255) NOT NULL,
    company_name VARCHAR(255),
    description TEXT NOT NULL,
    location VARCHAR(255),
    employment_type VARCHAR(50),
    experience_level VARCHAR(50),
    min_experience NUMERIC(4,1),
    max_experience NUMERIC(4,1),
    source_name VARCHAR(100),
    source_url VARCHAR(1000),
    published_at TIMESTAMP WITH TIME ZONE,
    expires_at TIMESTAMP WITH TIME ZONE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_job_offer_status
        CHECK (status IN ('ACTIVE', 'EXPIRED', 'ARCHIVED')),

    CONSTRAINT chk_job_experience
        CHECK (
            (min_experience IS NULL OR min_experience >= 0)
            AND
            (max_experience IS NULL OR max_experience >= 0)
            AND
            (
                min_experience IS NULL
                OR max_experience IS NULL
                OR min_experience <= max_experience
            )
        )
);

CREATE INDEX idx_job_offers_status
    ON job_offers(status);

CREATE INDEX idx_job_offers_location
    ON job_offers(location);

CREATE INDEX idx_job_offers_published
    ON job_offers(published_at);

CREATE TABLE job_skills (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_offer_id UUID NOT NULL,
    skill_id UUID NOT NULL,
    required BOOLEAN NOT NULL DEFAULT TRUE,
    importance_weight NUMERIC(5,2) NOT NULL DEFAULT 1.0,

    CONSTRAINT fk_job_skill_offer
        FOREIGN KEY (job_offer_id)
        REFERENCES job_offers(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_job_skill_skill
        FOREIGN KEY (skill_id)
        REFERENCES skills(id),

    CONSTRAINT uq_job_offer_skill
        UNIQUE (job_offer_id, skill_id),

    CONSTRAINT chk_job_skill_weight
        CHECK (importance_weight > 0)
);

CREATE INDEX idx_job_skills_offer
    ON job_skills(job_offer_id);

-- ============================================================
-- 6. MATCHING RESULTS
-- ============================================================

CREATE TABLE matching_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cv_analysis_id UUID NOT NULL,
    job_offer_id UUID NOT NULL,
    compatibility_score NUMERIC(5,2) NOT NULL,
    explanation TEXT,
    matching_status VARCHAR(30) NOT NULL DEFAULT 'COMPLETED',
    algorithm_version VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_matching_analysis
        FOREIGN KEY (cv_analysis_id)
        REFERENCES cv_analyses(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_matching_offer
        FOREIGN KEY (job_offer_id)
        REFERENCES job_offers(id)
        ON DELETE CASCADE,

    CONSTRAINT uq_analysis_job
        UNIQUE (cv_analysis_id, job_offer_id),

    CONSTRAINT chk_compatibility_score
        CHECK (compatibility_score BETWEEN 0 AND 100),

    CONSTRAINT chk_matching_status
        CHECK (matching_status IN ('COMPLETED', 'FAILED'))
);

CREATE INDEX idx_matching_score
    ON matching_results(compatibility_score DESC);

CREATE INDEX idx_matching_analysis
    ON matching_results(cv_analysis_id);

-- ============================================================
-- 7. MATCHING DETAILS
-- ============================================================

CREATE TABLE matching_details (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    matching_result_id UUID NOT NULL,
    skill_id UUID,
    skill_name VARCHAR(150) NOT NULL,
    match_status VARCHAR(30) NOT NULL,
    explanation TEXT,

    CONSTRAINT fk_matching_detail_result
        FOREIGN KEY (matching_result_id)
        REFERENCES matching_results(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_matching_detail_skill
        FOREIGN KEY (skill_id)
        REFERENCES skills(id)
        ON DELETE SET NULL,

    CONSTRAINT chk_matching_detail_status
        CHECK (match_status IN (
            'MATCHED',
            'MISSING',
            'PARTIAL'
        ))
);

CREATE INDEX idx_matching_details_result
    ON matching_details(matching_result_id);

-- ============================================================
-- END OF V1
-- ============================================================
