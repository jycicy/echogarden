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
    channel         VARCHAR(32) NOT NULL DEFAULT 'dev',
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
ALTER TABLE article ADD COLUMN IF NOT EXISTS channel VARCHAR(32) NOT NULL DEFAULT 'dev';

UPDATE article SET published_at = COALESCE(notion_created, created_at) WHERE published_at IS NULL;
UPDATE article SET status = CASE WHEN is_published THEN 'PUBLISHED' ELSE 'DRAFT' END WHERE status IS NULL;
UPDATE article SET channel = 'algo' WHERE (channel IS NULL OR channel = 'dev') AND tags IS NOT NULL AND ('算法' = ANY(tags) OR 'LeetCode' = ANY(tags) OR 'Algorithm' = ANY(tags));

CREATE INDEX IF NOT EXISTS idx_article_published ON article(is_published, is_pinned DESC, published_at DESC);
CREATE INDEX IF NOT EXISTS idx_article_channel ON article(channel, is_published);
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

-- Unified blog user table (ADMIN + USER roles)
CREATE TABLE IF NOT EXISTS blog_user (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(64) NOT NULL UNIQUE,
    email           VARCHAR(120),
    password_hash   VARCHAR(255) NOT NULL,
    display_name    VARCHAR(100) NOT NULL,
    avatar_url      TEXT,
    bio             TEXT,
    role            VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ACG collection table
CREATE TABLE IF NOT EXISTS acg_item (
    id              BIGSERIAL PRIMARY KEY,
    title           VARCHAR(255) NOT NULL,
    category        VARCHAR(32) NOT NULL DEFAULT 'ANIME',
    cover_url       TEXT,
    status          VARCHAR(32) NOT NULL DEFAULT 'COMPLETED',
    rating          INT NOT NULL DEFAULT 8,
    comment         TEXT,
    tags            VARCHAR(255)[],
    link_url        TEXT,
    article_slug    VARCHAR(200),
    is_featured     BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Moments (谈天说地)
CREATE TABLE IF NOT EXISTS moment (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT REFERENCES blog_user(id) ON DELETE SET NULL,
    author_name     VARCHAR(100) NOT NULL DEFAULT 'jycicy',
    author_avatar   TEXT DEFAULT '/avatar.jpg',
    content         TEXT NOT NULL,
    images          VARCHAR(1000)[],
    mood            VARCHAR(50),
    location        VARCHAR(100),
    likes_count     INT NOT NULL DEFAULT 0,
    is_pinned       BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS moment_comment (
    id              BIGSERIAL PRIMARY KEY,
    moment_id       BIGINT NOT NULL REFERENCES moment(id) ON DELETE CASCADE,
    user_id         BIGINT REFERENCES blog_user(id) ON DELETE SET NULL,
    author_name     VARCHAR(100) NOT NULL,
    author_avatar   TEXT,
    is_admin        BOOLEAN NOT NULL DEFAULT FALSE,
    content         TEXT NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_moment_created ON moment(is_pinned DESC, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_moment_comment_mid ON moment_comment(moment_id, created_at ASC);

-- Guestbook (留言板)
CREATE TABLE IF NOT EXISTS guestbook_message (
    id              BIGSERIAL PRIMARY KEY,
    parent_id       BIGINT REFERENCES guestbook_message(id) ON DELETE CASCADE,
    user_id         BIGINT REFERENCES blog_user(id) ON DELETE SET NULL,
    author_name     VARCHAR(100) NOT NULL,
    author_email    VARCHAR(120),
    author_avatar   TEXT,
    is_admin        BOOLEAN NOT NULL DEFAULT FALSE,
    content         TEXT NOT NULL,
    likes_count     INT NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_guestbook_created ON guestbook_message(created_at DESC);

-- Note: vector_store table will be created automatically by Spring AI PgVectorStore
