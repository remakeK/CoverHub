ALTER TABLE covers
    ADD CONSTRAINT uk_covers_creator_track_title
    UNIQUE (creator_id, original_track_id, title);
