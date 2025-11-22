ALTER TABLE events
    ADD campaign_start_date DATE NOT NULL,
    ADD campaign_end_date   DATE NOT NULL;

CREATE TABLE events_date
(
    event_id   bigint NOT NULL,
    event_date date NOT NULL,
    FOREIGN KEY (event_id) references events (id) ON DELETE CASCADE,
    PRIMARY KEY (event_id, event_date)
);