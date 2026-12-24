CREATE TABLE original_track_artists (
    track_id bigint NOT NULL REFERENCES original_tracks(id) ON DELETE CASCADE,
    credit_position integer NOT NULL,
    artist_id bigint NOT NULL REFERENCES original_artists(id),
    PRIMARY KEY (track_id, credit_position)
);

INSERT INTO original_track_artists (track_id, credit_position, artist_id)
SELECT id, 0, original_artist_id FROM original_tracks;

ALTER TABLE original_tracks ADD COLUMN artist_key varchar(64);
UPDATE original_tracks t
SET artist_key = encode(sha256(convert_to(a.music_brainz_id::text, 'UTF8')), 'hex')
FROM original_artists a WHERE a.id = t.original_artist_id;

ALTER TABLE original_tracks
    ALTER COLUMN artist_key SET NOT NULL,
    ADD UNIQUE (artist_key, normalized_title),
    DROP COLUMN original_artist_id;
