-- =============================================================================
-- HireReady – AI-Powered Placement Intelligence System
-- Normalized MySQL 8.0 Database Schema (Phase 2)
-- 13 Tables: 12 Core Domain Tables + 1 Master Skills Catalog
-- =============================================================================

CREATE DATABASE IF NOT EXISTS hireready_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hireready_db;

-- 1. USERS (Central authentication table for all roles)
CREATE TABLE IF NOT EXISTS users (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name       VARCHAR(120) NOT NULL,
    email           VARCHAR(150) NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    role            ENUM('STUDENT', 'RECRUITER', 'ADMIN') NOT NULL,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX idx_users_role (role)
) ENGINE=InnoDB;

-- 2. SKILLS (Master catalog for normalization, aliases, and family matching)
CREATE TABLE IF NOT EXISTS skills (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(80) NOT NULL,
    canonical_key   VARCHAR(80) NOT NULL,
    category        ENUM('LANGUAGE', 'FRAMEWORK', 'DATABASE', 'CLOUD_DEVOPS',
                         'CS_FUNDAMENTAL', 'WEB', 'AI_ML', 'TOOL', 'SOFT_SKILL') NOT NULL,
    skill_family    VARCHAR(50) NULL,
    aliases_json    JSON NULL,
    CONSTRAINT uk_skills_canonical UNIQUE (canonical_key),
    INDEX idx_skills_family (skill_family),
    INDEX idx_skills_category (category)
) ENGINE=InnoDB;

-- 3. STUDENT PROFILES
CREATE TABLE IF NOT EXISTS student_profiles (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    roll_number         VARCHAR(50) NULL,
    college_name        VARCHAR(150) NOT NULL,
    degree              VARCHAR(80) NOT NULL,
    branch              VARCHAR(80) NOT NULL,
    graduation_year     INT NOT NULL,
    cgpa                DECIMAL(4,2) NULL,
    phone               VARCHAR(20) NULL,
    linkedin_url        VARCHAR(255) NULL,
    github_url          VARCHAR(255) NULL,
    portfolio_url       VARCHAR(255) NULL,
    bio                 TEXT NULL,
    readiness_score     DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_student_user UNIQUE (user_id),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_student_cgpa CHECK (cgpa IS NULL OR (cgpa >= 0.00 AND cgpa <= 10.00)),
    INDEX idx_student_grad_cgpa (graduation_year, cgpa)
) ENGINE=InnoDB;

-- 4. RECRUITER PROFILES
CREATE TABLE IF NOT EXISTS recruiter_profiles (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    company_name        VARCHAR(150) NOT NULL,
    company_website     VARCHAR(255) NULL,
    industry            VARCHAR(100) NULL,
    company_size        VARCHAR(50) NULL,
    location            VARCHAR(120) NULL,
    designation         VARCHAR(100) NULL,
    company_description TEXT NULL,
    approval_status     ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    approved_by         BIGINT NULL,
    approved_at         TIMESTAMP NULL,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_recruiter_user UNIQUE (user_id),
    CONSTRAINT fk_recruiter_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_recruiter_approver FOREIGN KEY (approved_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_recruiter_status (approval_status)
) ENGINE=InnoDB;

-- 5. RESUMES
CREATE TABLE IF NOT EXISTS resumes (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id          BIGINT NOT NULL,
    original_filename   VARCHAR(255) NOT NULL,
    stored_filename     VARCHAR(255) NOT NULL,
    storage_path        VARCHAR(500) NOT NULL,
    file_size_bytes     BIGINT NOT NULL,
    raw_text            LONGTEXT NULL,
    education_json      JSON NULL,
    projects_json       JSON NULL,
    experience_json     JSON NULL,
    certifications_json JSON NULL,
    quality_score       INT NULL,
    quality_report_json JSON NULL,
    analysis_source     ENUM('LLM', 'LOCAL_NLP') NOT NULL DEFAULT 'LOCAL_NLP',
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    uploaded_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_resume_student FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE,
    CONSTRAINT chk_resume_quality CHECK (quality_score IS NULL OR (quality_score BETWEEN 0 AND 100)),
    INDEX idx_resume_student_active (student_id, is_active)
) ENGINE=InnoDB;

-- 6. EXTRACTED SKILLS
CREATE TABLE IF NOT EXISTS extracted_skills (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    resume_id           BIGINT NOT NULL,
    skill_id            BIGINT NOT NULL,
    proficiency_hint    ENUM('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'UNKNOWN') NOT NULL DEFAULT 'UNKNOWN',
    confidence_score    DECIMAL(4,3) NOT NULL DEFAULT 1.000,
    is_manual_override  BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uk_resume_skill UNIQUE (resume_id, skill_id),
    CONSTRAINT fk_ext_skill_resume FOREIGN KEY (resume_id) REFERENCES resumes(id) ON DELETE CASCADE,
    CONSTRAINT fk_ext_skill_master FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE RESTRICT,
    INDEX idx_ext_skill_skill (skill_id)
) ENGINE=InnoDB;

-- 7. JOBS
CREATE TABLE IF NOT EXISTS jobs (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    recruiter_id         BIGINT NOT NULL,
    title                VARCHAR(150) NOT NULL,
    description          TEXT NOT NULL,
    location             VARCHAR(120) NOT NULL,
    work_mode            ENUM('ONSITE', 'HYBRID', 'REMOTE') NOT NULL DEFAULT 'ONSITE',
    job_type             ENUM('FULL_TIME', 'INTERNSHIP', 'PPO') NOT NULL DEFAULT 'FULL_TIME',
    salary_min           DECIMAL(12,2) NULL,
    salary_max           DECIMAL(12,2) NULL,
    min_cgpa             DECIMAL(4,2) NOT NULL DEFAULT 0.00,
    eligible_branches    JSON NULL,
    eligible_grad_years  JSON NULL,
    application_deadline DATE NULL,
    status               ENUM('OPEN', 'CLOSED', 'DRAFT', 'REMOVED') NOT NULL DEFAULT 'OPEN',
    created_at           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_job_recruiter FOREIGN KEY (recruiter_id) REFERENCES recruiter_profiles(id) ON DELETE CASCADE,
    INDEX idx_jobs_status_deadline (status, application_deadline),
    INDEX idx_jobs_recruiter (recruiter_id)
) ENGINE=InnoDB;

-- 8. JOB REQUIREMENTS
CREATE TABLE IF NOT EXISTS job_requirements (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id              BIGINT NOT NULL,
    skill_id            BIGINT NOT NULL,
    requirement_type    ENUM('REQUIRED', 'PREFERRED') NOT NULL DEFAULT 'REQUIRED',
    weight              DECIMAL(4,2) NOT NULL DEFAULT 1.00,
    CONSTRAINT uk_job_skill UNIQUE (job_id, skill_id),
    CONSTRAINT fk_job_req_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    CONSTRAINT fk_job_req_skill FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE RESTRICT,
    INDEX idx_job_req_skill (skill_id)
) ENGINE=InnoDB;

-- 9. APPLICATIONS
CREATE TABLE IF NOT EXISTS applications (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id              BIGINT NOT NULL,
    student_id          BIGINT NOT NULL,
    resume_id           BIGINT NOT NULL,
    match_score         DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    exact_match_score   DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    matched_skills_json JSON NULL,
    missing_skills_json JSON NULL,
    status              ENUM('APPLIED', 'UNDER_REVIEW', 'SHORTLISTED',
                             'INTERVIEW_SCHEDULED', 'SELECTED', 'REJECTED') NOT NULL DEFAULT 'APPLIED',
    recruiter_notes     TEXT NULL,
    applied_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_application_job_student UNIQUE (job_id, student_id),
    CONSTRAINT fk_app_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    CONSTRAINT fk_app_student FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_app_resume FOREIGN KEY (resume_id) REFERENCES resumes(id) ON DELETE RESTRICT,
    INDEX idx_app_student_status (student_id, status),
    INDEX idx_app_job_score (job_id, match_score DESC)
) ENGINE=InnoDB;

-- 10. INTERVIEW QUESTIONS (Technical, Resume-Based, Company-Specific, Aptitude, Logical Reasoning)
CREATE TABLE IF NOT EXISTS interview_questions (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id          BIGINT NULL,
    resume_id           BIGINT NULL,
    category            ENUM('TECHNICAL', 'RESUME_BASED', 'COMPANY_SPECIFIC',
                             'APTITUDE', 'LOGICAL_REASONING') NOT NULL,
    topic               VARCHAR(80) NOT NULL,
    company_name        VARCHAR(120) NULL,
    difficulty          ENUM('EASY', 'MEDIUM', 'HARD') NOT NULL DEFAULT 'MEDIUM',
    question_text       TEXT NOT NULL,
    options_json        JSON NULL,
    correct_option      VARCHAR(10) NULL,
    sample_answer       TEXT NOT NULL,
    explanation         TEXT NULL,
    source              ENUM('CURATED', 'LLM', 'LOCAL_TEMPLATE') NOT NULL DEFAULT 'CURATED',
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_iq_student FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_iq_resume FOREIGN KEY (resume_id) REFERENCES resumes(id) ON DELETE SET NULL,
    INDEX idx_iq_filter (category, topic, difficulty)
) ENGINE=InnoDB;

-- 11. INTERVIEW RESULTS
CREATE TABLE IF NOT EXISTS interview_results (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id          BIGINT NOT NULL,
    question_id         BIGINT NOT NULL,
    student_answer      TEXT NULL,
    is_correct          BOOLEAN NULL,
    self_confidence     ENUM('LOW', 'MEDIUM', 'HIGH') NULL,
    score_awarded       DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    feedback            TEXT NULL,
    attempted_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ir_student FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_ir_question FOREIGN KEY (question_id) REFERENCES interview_questions(id) ON DELETE CASCADE,
    INDEX idx_ir_student_date (student_id, attempted_at DESC)
) ENGINE=InnoDB;

-- 12. SKILL RECOMMENDATIONS
CREATE TABLE IF NOT EXISTS skill_recommendations (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id          BIGINT NOT NULL,
    skill_id            BIGINT NOT NULL,
    source_job_id       BIGINT NULL,
    priority            ENUM('HIGH', 'MEDIUM', 'LOW') NOT NULL DEFAULT 'MEDIUM',
    reason              VARCHAR(255) NOT NULL,
    learning_plan       TEXT NULL,
    resource_links_json JSON NULL,
    status              ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED') NOT NULL DEFAULT 'PENDING',
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_student_rec_skill UNIQUE (student_id, skill_id),
    CONSTRAINT fk_sr_student FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_sr_skill FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE RESTRICT,
    CONSTRAINT fk_sr_job FOREIGN KEY (source_job_id) REFERENCES jobs(id) ON DELETE SET NULL,
    INDEX idx_sr_student_status (student_id, status)
) ENGINE=InnoDB;

-- 13. NOTIFICATIONS
CREATE TABLE IF NOT EXISTS notifications (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    title               VARCHAR(150) NOT NULL,
    message             TEXT NOT NULL,
    type                ENUM('APPLICATION_UPDATE', 'NEW_JOB_MATCH', 'RESUME_ANALYZED',
                             'RECRUITER_APPROVAL', 'SYSTEM') NOT NULL DEFAULT 'SYSTEM',
    reference_id        BIGINT NULL,
    is_read             BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_notif_user_unread (user_id, is_read, created_at DESC)
) ENGINE=InnoDB;
