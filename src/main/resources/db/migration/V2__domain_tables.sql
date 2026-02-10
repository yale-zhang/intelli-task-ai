-- Domain tables for IntelliTask AI
-- User profiles
CREATE TABLE IF NOT EXISTS user_profiles (
    id VARCHAR(50) PRIMARY KEY,
    nickname VARCHAR(50),
    avatar VARCHAR(255),
    grade VARCHAR(20),
    school VARCHAR(100)
);

-- Homework tasks
CREATE TABLE IF NOT EXISTS homework_tasks (
    id VARCHAR(50) PRIMARY KEY,
    user_id VARCHAR(50) NOT NULL REFERENCES user_profiles(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    subject VARCHAR(50) NOT NULL,
    category VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL,
    content TEXT,
    deadline VARCHAR(50),
    source VARCHAR(100),
    submission_image TEXT,
    result JSONB,
    timestamp TIMESTAMP NOT NULL
);

-- Learning plans
CREATE TABLE IF NOT EXISTS learning_plans (
    id VARCHAR(50) PRIMARY KEY,
    user_id VARCHAR(50) NOT NULL REFERENCES user_profiles(id) ON DELETE CASCADE,
    source_task_id VARCHAR(50),
    source_task_title VARCHAR(200),
    source_task_subject VARCHAR(50),
    focus_area VARCHAR(200) NOT NULL,
    deep_analysis TEXT,
    tasks JSONB,
    created_at TIMESTAMP NOT NULL
);

-- App settings
CREATE TABLE IF NOT EXISTS app_settings (
    id VARCHAR(50) PRIMARY KEY REFERENCES user_profiles(id) ON DELETE CASCADE,
    ai_provider VARCHAR(50),
    gemini_api_key TEXT,
    supabase_url TEXT,
    supabase_key TEXT,
    settings JSONB
);

-- Add missing columns if tables already exist
ALTER TABLE user_profiles ADD COLUMN IF NOT EXISTS school VARCHAR(100);

ALTER TABLE homework_tasks ADD COLUMN IF NOT EXISTS content TEXT;
ALTER TABLE homework_tasks ADD COLUMN IF NOT EXISTS deadline VARCHAR(50);
ALTER TABLE homework_tasks ADD COLUMN IF NOT EXISTS source VARCHAR(100);
ALTER TABLE homework_tasks ADD COLUMN IF NOT EXISTS submission_image TEXT;

ALTER TABLE learning_plans ADD COLUMN IF NOT EXISTS source_task_title VARCHAR(200);
ALTER TABLE learning_plans ADD COLUMN IF NOT EXISTS source_task_subject VARCHAR(50);

ALTER TABLE app_settings ADD COLUMN IF NOT EXISTS settings JSONB;
