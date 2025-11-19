CREATE TABLE shows
(
    id          BIGSERIAL PRIMARY KEY,
    name        TEXT NOT NULL UNIQUE,
    description TEXT,
    created_at  TIMESTAMP,
    updated_at  TIMESTAMP,
    created_by  TEXT,
    updated_by  TEXT
);

-- create junction table for show -> linked pages (GA page_path)
CREATE TABLE show_linked_pages
(
    show_id   bigint NOT NULL,
    page_path text   NOT NULL,
    PRIMARY KEY (show_id, page_path),
    CONSTRAINT fk_show_linked_pages_show FOREIGN KEY (show_id) REFERENCES shows (id) ON DELETE CASCADE
);

-- create junction table for show -> campaigns (Meta campaign_name)
CREATE TABLE show_campaigns
(
    show_id       bigint NOT NULL,
    campaign_name text   NOT NULL,
    PRIMARY KEY (show_id, campaign_name),
    CONSTRAINT fk_show_campaigns_show FOREIGN KEY (show_id) REFERENCES shows (id) ON DELETE CASCADE
);

-- create indexes for faster lookups on raw data
CREATE INDEX idx_show_linked_pages_page_path ON show_linked_pages (page_path);
CREATE INDEX idx_show_campaigns_campaign_name ON show_campaigns (campaign_name);
