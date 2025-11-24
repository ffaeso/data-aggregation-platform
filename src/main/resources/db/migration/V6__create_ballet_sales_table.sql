DROP TABLE IF EXISTS ballet_sales_reports CASCADE;

CREATE TABLE ballet_sales
(
    id BIGSERIAL PRIMARY KEY,

    report_date DATE NOT NULL UNIQUE,
    event_date DATE NOT NULL,
    show_name TEXT NOT NULL,

    -- common fields
    tickets_sold INTEGER NOT NULL,
    rolling_ticket_sales INTEGER,
    daily_revenue DECIMAL(10, 2),
    rolling_revenue DECIMAL(10, 2),

    data_source VARCHAR(20) NOT NULL CHECK (data_source IN ('LEGACY', 'CURRENT')),

    -- (current, 008 and beyond) only fields
    -- null for LEGACY
    real_revenue_per_day DECIMAL(10, 2),
    tier_breakdown JSONB,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_event_date ON ballet_sales(event_date);
CREATE INDEX idx_report_date ON ballet_sales(report_date);
CREATE INDEX idx_data_source ON ballet_sales(data_source);
CREATE INDEX idx_show_name ON ballet_sales(show_name);