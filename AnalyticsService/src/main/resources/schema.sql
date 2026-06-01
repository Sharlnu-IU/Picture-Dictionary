-- Analytics database schema

-- Track category views
CREATE TABLE IF NOT EXISTS category_analytics (
    id BIGSERIAL PRIMARY KEY,
    category_id BIGINT NOT NULL UNIQUE,
    category_name VARCHAR(100) NOT NULL,
    view_count BIGINT DEFAULT 0,
    last_viewed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Track topic views
CREATE TABLE IF NOT EXISTS topic_analytics (
    id BIGSERIAL PRIMARY KEY,
    topic_id BIGINT NOT NULL UNIQUE,
    topic_name VARCHAR(100) NOT NULL,
    category_id BIGINT NOT NULL,
    category_name VARCHAR(100) NOT NULL,
    view_count BIGINT DEFAULT 0,
    last_viewed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for faster queries on view counts
CREATE INDEX IF NOT EXISTS idx_category_view_count ON category_analytics(view_count DESC);
CREATE INDEX IF NOT EXISTS idx_topic_view_count ON topic_analytics(view_count DESC);
CREATE INDEX IF NOT EXISTS idx_topic_category ON topic_analytics(category_id);
