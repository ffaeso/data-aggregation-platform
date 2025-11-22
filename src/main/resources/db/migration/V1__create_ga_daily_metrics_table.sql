CREATE TABLE ga_metrics
(
    id          BIGSERIAL PRIMARY KEY,
    new_users   INTEGER NOT NULL,
    total_users INTEGER NOT NULL,
    page_path   TEXT,
    metric_date DATE    NOT NULL,
    UNIQUE (page_path, metric_date)
);

-- create index for fast date-based queries (most recent first)
CREATE INDEX idx_ga_metrics_date ON ga_metrics (metric_date DESC);

-- create index for pagepath-based queries (getting data on specific events)
CREATE INDEX idx_ga_pagepath ON ga_metrics (page_path);