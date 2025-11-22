CREATE TABLE events
(
    id          BIGSERIAL PRIMARY KEY,
    name        TEXT NOT NULL UNIQUE,
    description TEXT,
    created_at  TIMESTAMP,
    updated_at  TIMESTAMP,
    created_by  TEXT,
    updated_by  TEXT
);

-- create junction table for event -> linked pages (GA page_path)
CREATE TABLE event_linked_pages
(
    event_id bigint NOT NULL,
    page_path text   NOT NULL,
    PRIMARY KEY (event_id, page_path),
    CONSTRAINT fk_event_linked_pages_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE
);

-- create junction table for event -> campaigns (Meta campaign_name)
CREATE TABLE event_campaigns
(
    event_id bigint NOT NULL,
    campaign_name text   NOT NULL,
    PRIMARY KEY (event_id, campaign_name),
    CONSTRAINT fk_event_campaigns_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE
);

-- create indexes for faster lookups on raw data
CREATE INDEX idx_event_linked_pages_page_path ON event_linked_pages (page_path);
CREATE INDEX idx_event_campaigns_campaign_name ON event_campaigns (campaign_name);
