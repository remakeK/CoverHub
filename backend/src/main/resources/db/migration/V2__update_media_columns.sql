ALTER TABLE covers
    RENAME COLUMN thumbnail_url TO thumbnail_object_key;

ALTER TABLE users
    RENAME COLUMN photo_link TO photo_object_key;

ALTER TABLE media_assets
    ALTER COLUMN media_status SET NOT NULL;