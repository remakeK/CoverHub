ALTER TABLE covers
    ADD COLUMN likes BIGINT NOT NULL DEFAULT 0,
    ADD COLUMN dislikes BIGINT NOT NULL DEFAULT 0;

UPDATE covers c
SET likes = (
    SELECT COUNT(*)
    FROM ratings r
    WHERE r.cover_id = c.id
      AND r.rating = true
),
    dislikes = (
    SELECT COUNT(*)
    FROM ratings r
    WHERE r.cover_id = c.id
      AND r.rating = false
);

ALTER TABLE covers
    ADD CONSTRAINT covers_likes_non_negative
        CHECK (likes >= 0),
    ADD CONSTRAINT covers_dislikes_non_negative
        CHECK (dislikes >= 0);

ALTER TABLE covers
ADD COLUMN popularity BIGINT
GENERATED ALWAYS AS (
    views + likes * 10 - dislikes * 5
) STORED;