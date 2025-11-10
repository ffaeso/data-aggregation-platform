CREATE TABLE ballet_sales_reports
(
    id                      BIGSERIAL PRIMARY KEY,
    event_date              DATE NOT NULL UNIQUE,
    total_sales_quantity    INTEGER NOT NULL,
    total_sales_value       DECIMAL(10,2) NOT NULL,
    processed_at            TIMESTAMP NOT NULL,
    ticket_details          JSONB
);

CREATE INDEX idx_ballet_event_date ON ballet_sales_reports(event_date);