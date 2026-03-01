-- ============================================================
-- Content Service Schema - V1 Initial Migration
-- ============================================================

-- Contents table
CREATE TABLE contents (
    id                  UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    title               VARCHAR(255)    NOT NULL,
    slug                VARCHAR(300)    NOT NULL,
    description         VARCHAR(2000),
    content_type        VARCHAR(50),
    status              VARCHAR(50)     NOT NULL DEFAULT 'DRAFT',
    release_year        INTEGER,
    duration            INTEGER,
    maturity_rating     VARCHAR(50),
    language            VARCHAR(50),
    thumbnail_url       VARCHAR(500),
    banner_url          VARCHAR(500),
    trailer_url         VARCHAR(500),
    video_asset_path    VARCHAR(500),
    hls_manifest_url    VARCHAR(500),
    average_rating      DOUBLE PRECISION DEFAULT 0.0,
    rating_count        INTEGER         DEFAULT 0,
    view_count          BIGINT          DEFAULT 0,
    featured            BOOLEAN         NOT NULL DEFAULT FALSE,
    published_at        TIMESTAMP,
    created_by          UUID,
    created_at          TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP       NOT NULL DEFAULT NOW(),
    version             BIGINT          DEFAULT 0,

    CONSTRAINT uk_contents_slug UNIQUE (slug)
);

-- Categories table
CREATE TABLE categories (
    id                  UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    name                VARCHAR(100)    NOT NULL,
    slug                VARCHAR(150)    NOT NULL,
    description         VARCHAR(500),
    icon_url            VARCHAR(500),
    parent_category_id  UUID,
    active              BOOLEAN         NOT NULL DEFAULT TRUE,
    display_order       INTEGER         DEFAULT 0,
    created_at          TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP       NOT NULL DEFAULT NOW(),
    version             BIGINT          DEFAULT 0,

    CONSTRAINT uk_categories_name UNIQUE (name),
    CONSTRAINT uk_categories_slug UNIQUE (slug),
    CONSTRAINT fk_categories_parent FOREIGN KEY (parent_category_id)
        REFERENCES categories (id) ON DELETE SET NULL
);

-- Tags table
CREATE TABLE tags (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(100)    NOT NULL,
    slug            VARCHAR(150)    NOT NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    version         BIGINT          DEFAULT 0,

    CONSTRAINT uk_tags_name UNIQUE (name),
    CONSTRAINT uk_tags_slug UNIQUE (slug)
);

-- Seasons table
CREATE TABLE seasons (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    content_id      UUID            NOT NULL,
    season_number   INTEGER         NOT NULL,
    title           VARCHAR(255),
    description     VARCHAR(2000),
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    version         BIGINT          DEFAULT 0,

    CONSTRAINT fk_seasons_content FOREIGN KEY (content_id)
        REFERENCES contents (id) ON DELETE CASCADE
);

-- Episodes table
CREATE TABLE episodes (
    id                  UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    season_id           UUID            NOT NULL,
    episode_number      INTEGER         NOT NULL,
    title               VARCHAR(255)    NOT NULL,
    description         VARCHAR(2000),
    duration            INTEGER,
    thumbnail_url       VARCHAR(500),
    video_asset_path    VARCHAR(500),
    hls_manifest_url    VARCHAR(500),
    status              VARCHAR(50)     NOT NULL DEFAULT 'DRAFT',
    created_at          TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP       NOT NULL DEFAULT NOW(),
    version             BIGINT          DEFAULT 0,

    CONSTRAINT fk_episodes_season FOREIGN KEY (season_id)
        REFERENCES seasons (id) ON DELETE CASCADE
);

-- Content-Categories join table
CREATE TABLE content_categories (
    content_id      UUID            NOT NULL,
    category_id     UUID            NOT NULL,

    CONSTRAINT pk_content_categories PRIMARY KEY (content_id, category_id),
    CONSTRAINT fk_cc_content FOREIGN KEY (content_id)
        REFERENCES contents (id) ON DELETE CASCADE,
    CONSTRAINT fk_cc_category FOREIGN KEY (category_id)
        REFERENCES categories (id) ON DELETE CASCADE
);

-- Content-Tags join table
CREATE TABLE content_tags (
    content_id      UUID            NOT NULL,
    tag_id          UUID            NOT NULL,

    CONSTRAINT pk_content_tags PRIMARY KEY (content_id, tag_id),
    CONSTRAINT fk_ct_content FOREIGN KEY (content_id)
        REFERENCES contents (id) ON DELETE CASCADE,
    CONSTRAINT fk_ct_tag FOREIGN KEY (tag_id)
        REFERENCES tags (id) ON DELETE CASCADE
);

-- ============================================================
-- Indexes
-- ============================================================

-- Contents indexes
CREATE INDEX idx_contents_slug              ON contents (slug);
CREATE INDEX idx_contents_status            ON contents (status);
CREATE INDEX idx_contents_content_type      ON contents (content_type);
CREATE INDEX idx_contents_featured          ON contents (featured) WHERE featured = TRUE;
CREATE INDEX idx_contents_created_by        ON contents (created_by);
CREATE INDEX idx_contents_published_at      ON contents (published_at);
CREATE INDEX idx_contents_title_lower       ON contents (LOWER(title));

-- Categories indexes
CREATE INDEX idx_categories_slug            ON categories (slug);
CREATE INDEX idx_categories_parent          ON categories (parent_category_id);
CREATE INDEX idx_categories_active          ON categories (active) WHERE active = TRUE;

-- Tags indexes
CREATE INDEX idx_tags_slug                  ON tags (slug);
CREATE INDEX idx_tags_name_lower            ON tags (LOWER(name));

-- Seasons indexes
CREATE INDEX idx_seasons_content_id         ON seasons (content_id);
CREATE INDEX idx_seasons_content_number     ON seasons (content_id, season_number);

-- Episodes indexes
CREATE INDEX idx_episodes_season_id         ON episodes (season_id);
CREATE INDEX idx_episodes_season_number     ON episodes (season_id, episode_number);

-- Join table indexes
CREATE INDEX idx_content_categories_category ON content_categories (category_id);
CREATE INDEX idx_content_tags_tag           ON content_tags (tag_id);
