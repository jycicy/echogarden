-- Enable pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Article table
CREATE TABLE IF NOT EXISTS article (
    id              BIGSERIAL PRIMARY KEY,
    notion_id       VARCHAR(64) NOT NULL UNIQUE,
    title           VARCHAR(500) NOT NULL,
    slug            VARCHAR(200) NOT NULL UNIQUE,
    summary         TEXT,
    content_md      TEXT,
    content_json    TEXT,
    tags            VARCHAR(500)[],
    view_count      INT NOT NULL DEFAULT 0,
    is_published    BOOLEAN NOT NULL DEFAULT TRUE,
    notion_created  TIMESTAMPTZ,
    notion_updated  TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Add content_json column if it doesn't exist (migration)
ALTER TABLE article ADD COLUMN IF NOT EXISTS content_json TEXT;

CREATE INDEX IF NOT EXISTS idx_article_published ON article(is_published, notion_updated DESC);
CREATE INDEX IF NOT EXISTS idx_article_tags ON article USING GIN(tags);

-- Article images mapping table
CREATE TABLE IF NOT EXISTS article_images (
    id              BIGSERIAL PRIMARY KEY,
    article_id      BIGINT NOT NULL REFERENCES article(id) ON DELETE CASCADE,
    remote_url      TEXT NOT NULL,
    local_name      VARCHAR(255) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE(article_id, remote_url)
);

CREATE INDEX IF NOT EXISTS idx_article_images_article ON article_images(article_id);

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
