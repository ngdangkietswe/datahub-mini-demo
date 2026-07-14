-- Create metadata schema
CREATE SCHEMA IF NOT EXISTS metadata;

-- datasets table with JSONB schema column
CREATE TABLE metadata.datasets (
    id          BIGSERIAL PRIMARY KEY,
    name        TEXT NOT NULL UNIQUE,
    owner       TEXT,
    description TEXT,
    schema      JSONB,
    created_at  TIMESTAMPTZ DEFAULT NOW()
);

-- dataset_linage table (retained from current)
CREATE TABLE metadata.dataset_linage (
    id                BIGSERIAL PRIMARY KEY,
    dataset_id        BIGINT NOT NULL REFERENCES metadata.datasets(id) ON DELETE CASCADE,
    upstream_dataset  TEXT
);

-- Index for lineage lookups
CREATE INDEX idx_dataset_linage_dataset_id ON metadata.dataset_linage(dataset_id);
CREATE INDEX idx_dataset_linage_upstream ON metadata.dataset_linage(upstream_dataset);