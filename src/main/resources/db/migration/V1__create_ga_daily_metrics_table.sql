CREATE TABLE ga_daily_metrics
(
    id          BIGSERIAL PRIMARY KEY,
    new_users   INTEGER NOT NULL,
    total_users INTEGER NOT NULL,
    metric_date DATE    NOT NULL UNIQUE
);

-- create index for fast date-based queries (most recent first)
CREATE INDEX idx_ga_metrics_date ON ga_daily_metrics (metric_date DESC);