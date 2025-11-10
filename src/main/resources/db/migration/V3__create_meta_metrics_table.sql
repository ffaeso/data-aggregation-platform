CREATE TABLE meta_metrics
(
    id            BIGSERIAL PRIMARY KEY,
    campaign_name TEXT           NOT NULL,
    metric_date   DATE           NOT NULL,
    spend         DECIMAL(10, 2) NOT NULL,
    add_to_cart   INTEGER        NOT NULL,
    UNIQUE (campaign_name, metric_date)
);

-- Index for fast date-based queries (most recent first)
CREATE INDEX idx_meta_metrics_date ON meta_metrics (metric_date DESC);

-- Index for campaign-based queries
CREATE INDEX idx_meta_metrics_campaign ON meta_metrics (campaign_name);
