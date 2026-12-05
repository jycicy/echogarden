-- Enable pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Article table
CREATE TABLE IF NOT EXISTS article (
    id              BIGSERIAL PRIMARY KEY,
    notion_id       VARCHAR(64) UNIQUE,
    title           VARCHAR(500) NOT NULL,
    slug            VARCHAR(200) NOT NULL UNIQUE,
    summary         TEXT,
    content_md      TEXT,
    content_json    TEXT,
    cover_image     TEXT,
    tags            VARCHAR(500)[],
    view_count      INT NOT NULL DEFAULT 0,
    is_published    BOOLEAN NOT NULL DEFAULT TRUE,
    is_pinned       BOOLEAN NOT NULL DEFAULT FALSE,
    status          VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED',
    source          VARCHAR(20) NOT NULL DEFAULT 'local',
    word_count      INT NOT NULL DEFAULT 0,
    reading_time    INT NOT NULL DEFAULT 1,
    published_at    TIMESTAMPTZ,
    notion_created  TIMESTAMPTZ,
    notion_updated  TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Migrations for existing databases
ALTER TABLE article ALTER COLUMN notion_id DROP NOT NULL;
ALTER TABLE article ADD COLUMN IF NOT EXISTS content_json TEXT;
ALTER TABLE article ADD COLUMN IF NOT EXISTS cover_image TEXT;
ALTER TABLE article ADD COLUMN IF NOT EXISTS is_pinned BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE article ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED';
ALTER TABLE article ADD COLUMN IF NOT EXISTS source VARCHAR(20) NOT NULL DEFAULT 'notion';
ALTER TABLE article ADD COLUMN IF NOT EXISTS word_count INT NOT NULL DEFAULT 0;
ALTER TABLE article ADD COLUMN IF NOT EXISTS reading_time INT NOT NULL DEFAULT 1;
ALTER TABLE article ADD COLUMN IF NOT EXISTS published_at TIMESTAMPTZ;

UPDATE article SET published_at = COALESCE(notion_created, created_at) WHERE published_at IS NULL;
UPDATE article SET status = CASE WHEN is_published THEN 'PUBLISHED' ELSE 'DRAFT' END WHERE status IS NULL;

CREATE INDEX IF NOT EXISTS idx_article_published ON article(is_published, is_pinned DESC, published_at DESC);
CREATE INDEX IF NOT EXISTS idx_article_tags ON article USING GIN(tags);

-- Article images mapping table (kept for legacy Notion image localization)
CREATE TABLE IF NOT EXISTS article_images (
    id              BIGSERIAL PRIMARY KEY,
    article_id      BIGINT NOT NULL REFERENCES article(id) ON DELETE CASCADE,
    remote_url      TEXT NOT NULL,
    local_name      VARCHAR(255) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE(article_id, remote_url)
);

CREATE INDEX IF NOT EXISTS idx_article_images_article ON article_images(article_id);

-- Admin user table
CREATE TABLE IF NOT EXISTS admin_user (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(64) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    display_name    VARCHAR(100) NOT NULL DEFAULT 'jycicy',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Unified media assets table (local storage now, R2-ready later)
CREATE TABLE IF NOT EXISTS media_asset (
    id              BIGSERIAL PRIMARY KEY,
    file_key        VARCHAR(255) NOT NULL UNIQUE,
    original_name   VARCHAR(255),
    content_type    VARCHAR(100),
    size_bytes      BIGINT NOT NULL DEFAULT 0,
    storage_type    VARCHAR(20) NOT NULL DEFAULT 'local',
    url             TEXT NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_media_created ON media_asset(created_at DESC);

-- Site settings KV table
CREATE TABLE IF NOT EXISTS site_setting (
    setting_key     VARCHAR(100) PRIMARY KEY,
    setting_value   TEXT,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- AI conversation history table
CREATE TABLE IF NOT EXISTS ai_conversation (
    id              BIGSERIAL PRIMARY KEY,
    session_id      VARCHAR(64) NOT NULL,
    role            VARCHAR(20) NOT NULL,
    content         TEXT NOT NULL,
    article_id      BIGINT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_conv_session ON ai_conversation(session_id, created_at);

-- Note: vector_store table will be created automatically by Spring AI PgVectorStore
