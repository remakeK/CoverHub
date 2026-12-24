-- Development-only seed data. This is intentionally not a Flyway migration.
-- It is safe to run more than once: the script does not duplicate its rows.
--
-- Test accounts (password for both): password
--   demo.alina@example.test
--   demo.boris@example.test

BEGIN;

INSERT INTO categories (category_title)
SELECT source.category_title
FROM (
    VALUES
        ('FULL_COVER'),
        ('INSTRUMENTAL'),
        ('VOCAL'),
        ('GUITAR'),
        ('BASS'),
        ('PIANO'),
        ('DRUMS'),
        ('OTHER')
) AS source(category_title)
WHERE NOT EXISTS (
    SELECT 1
    FROM categories category
    WHERE category.category_title = source.category_title
);

INSERT INTO users (name, email, password, role, created_at)
VALUES
    (
        'Алина Демонстрационная',
        'demo.alina@example.test',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
        'ROLE_USER',
        NOW() - INTERVAL '30 days'
    ),
    (
        'Борис Демонстрационный',
        'demo.boris@example.test',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
        'ROLE_USER',
        NOW() - INTERVAL '25 days'
    )
ON CONFLICT (email) DO NOTHING;

INSERT INTO original_artists (music_brainz_id, name)
VALUES
    ('00000000-0000-0000-0000-000000000001', 'Rick Astley'),
    ('00000000-0000-0000-0000-000000000002', 'The Weeknd'),
    ('00000000-0000-0000-0000-000000000003', 'Ed Sheeran'),
    ('00000000-0000-0000-0000-000000000004', 'Imagine Dragons'),
    ('00000000-0000-0000-0000-000000000005', 'OneRepublic'),
    ('00000000-0000-0000-0000-000000000006', 'Adele'),
    ('00000000-0000-0000-0000-000000000007', 'Coldplay')
ON CONFLICT (music_brainz_id) DO UPDATE
SET name = EXCLUDED.name;

WITH seeded_tracks AS (
INSERT INTO original_tracks (
    title,
    normalized_title,
    status,
    artist_key
)
SELECT
    source.title,
    source.normalized_title,
    'INUSE',
    encode(sha256(convert_to(artist.music_brainz_id::text, 'UTF8')), 'hex')
FROM (
    VALUES
        ('Never Gonna Give You Up', 'never gonna give you up', '00000000-0000-0000-0000-000000000001'::uuid),
        ('Blinding Lights', 'blinding lights', '00000000-0000-0000-0000-000000000002'::uuid),
        ('Shape of You', 'shape of you', '00000000-0000-0000-0000-000000000003'::uuid),
        ('Perfect', 'perfect', '00000000-0000-0000-0000-000000000003'::uuid),
        ('Believer', 'believer', '00000000-0000-0000-0000-000000000004'::uuid),
        ('Counting Stars', 'counting stars', '00000000-0000-0000-0000-000000000005'::uuid),
        ('Someone Like You', 'someone like you', '00000000-0000-0000-0000-000000000006'::uuid),
        ('Viva la Vida', 'viva la vida', '00000000-0000-0000-0000-000000000007'::uuid)
) AS source(title, normalized_title, artist_music_brainz_id)
JOIN original_artists artist
    ON artist.music_brainz_id = source.artist_music_brainz_id
ON CONFLICT (artist_key, normalized_title) DO UPDATE
SET title = EXCLUDED.title,
    status = 'INUSE'
RETURNING id, artist_key
)
INSERT INTO original_track_artists (track_id, credit_position, artist_id)
SELECT t.id, 0, a.id FROM seeded_tracks t
JOIN original_artists a ON t.artist_key = encode(sha256(convert_to(a.music_brainz_id::text, 'UTF8')), 'hex')
ON CONFLICT (track_id, credit_position) DO NOTHING;

WITH source(
    title,
    description,
    youtube_url,
    category_title,
    artist_music_brainz_id,
    normalized_title,
    creator_email,
    days_ago,
    views
) AS (
    VALUES
        ('[Демо] Рок-версия Never Gonna Give You Up', 'Энергичный кавер в рок-аранжировке.', 'https://www.youtube.com/watch?v=dQw4w9WgXcQ', 'FULL_COVER', '00000000-0000-0000-0000-000000000001'::uuid, 'never gonna give you up', 'demo.alina@example.test', 1, 318),
        ('[Демо] Акустика Never Gonna Give You Up', 'Акустическое исполнение для теста каталога.', 'https://www.youtube.com/watch?v=3JZ_D3ELwOQ', 'VOCAL', '00000000-0000-0000-0000-000000000001'::uuid, 'never gonna give you up', 'demo.boris@example.test', 2, 194),
        ('[Демо] Blinding Lights на пианино', 'Инструментальная фортепианная версия.', 'https://www.youtube.com/watch?v=kJQP7kiw5Fk', 'PIANO', '00000000-0000-0000-0000-000000000002'::uuid, 'blinding lights', 'demo.alina@example.test', 3, 451),
        ('[Демо] Blinding Lights — вокал', 'Вокальный кавер с минимальным сопровождением.', 'https://www.youtube.com/watch?v=09R8_2nJtjg', 'VOCAL', '00000000-0000-0000-0000-000000000002'::uuid, 'blinding lights', 'demo.boris@example.test', 4, 377),
        ('[Демо] Shape of You — гитара', 'Гитарная аранжировка без вокала.', 'https://www.youtube.com/watch?v=RgKAFK5djSk', 'GUITAR', '00000000-0000-0000-0000-000000000003'::uuid, 'shape of you', 'demo.alina@example.test', 5, 287),
        ('[Демо] Shape of You — полный кавер', 'Полное исполнение песни группой.', 'https://www.youtube.com/watch?v=CevxZvSJLk8', 'FULL_COVER', '00000000-0000-0000-0000-000000000003'::uuid, 'shape of you', 'demo.boris@example.test', 6, 526),
        ('[Демо] Perfect — вокальная версия', 'Неспешный вокальный кавер.', 'https://www.youtube.com/watch?v=YQHsXMglC9A', 'VOCAL', '00000000-0000-0000-0000-000000000003'::uuid, 'perfect', 'demo.alina@example.test', 7, 165),
        ('[Демо] Perfect — бас', 'Басовая партия для разбора.', 'https://www.youtube.com/watch?v=fRh_vgS2dFE', 'BASS', '00000000-0000-0000-0000-000000000003'::uuid, 'perfect', 'demo.boris@example.test', 8, 219),
        ('[Демо] Believer — барабаны', 'Ритмический кавер на ударных.', 'https://www.youtube.com/watch?v=JGwWNGJdvx8', 'DRUMS', '00000000-0000-0000-0000-000000000004'::uuid, 'believer', 'demo.alina@example.test', 9, 608),
        ('[Демо] Believer — инструментал', 'Инструментальная версия без вокала.', 'https://www.youtube.com/watch?v=hT_nvWreIhg', 'INSTRUMENTAL', '00000000-0000-0000-0000-000000000004'::uuid, 'believer', 'demo.boris@example.test', 10, 341),
        ('[Демо] Counting Stars — полный кавер', 'Кавер для проверки популярной сортировки.', 'https://www.youtube.com/watch?v=OPf0YbXqDm0', 'FULL_COVER', '00000000-0000-0000-0000-000000000005'::uuid, 'counting stars', 'demo.alina@example.test', 11, 729),
        ('[Демо] Counting Stars — гитара', 'Гитарный вариант песни.', 'https://www.youtube.com/watch?v=60ItHLz5WEA', 'GUITAR', '00000000-0000-0000-0000-000000000005'::uuid, 'counting stars', 'demo.boris@example.test', 12, 256),
        ('[Демо] Someone Like You — пианино', 'Фортепианная интерпретация.', 'https://www.youtube.com/watch?v=pRpeEdMmmQ0', 'PIANO', '00000000-0000-0000-0000-000000000006'::uuid, 'someone like you', 'demo.alina@example.test', 13, 474),
        ('[Демо] Someone Like You — вокал', 'Вокальное исполнение песни.', 'https://www.youtube.com/watch?v=2Vv-BfVoq4g', 'VOCAL', '00000000-0000-0000-0000-000000000006'::uuid, 'someone like you', 'demo.boris@example.test', 14, 392),
        ('[Демо] Viva la Vida — полный кавер', 'Полная кавер-версия с группой.', 'https://www.youtube.com/watch?v=lp-EO5I60KA', 'FULL_COVER', '00000000-0000-0000-0000-000000000007'::uuid, 'viva la vida', 'demo.alina@example.test', 15, 684),
        ('[Демо] Viva la Vida — другое исполнение', 'Экспериментальная аранжировка.', 'https://www.youtube.com/watch?v=e-ORhEE9VVg', 'OTHER', '00000000-0000-0000-0000-000000000007'::uuid, 'viva la vida', 'demo.boris@example.test', 16, 311)
)
INSERT INTO covers (
    title,
    description,
    youtube_url,
    views,
    status,
    created_at,
    category_id,
    creator_id,
    original_track_id
)
SELECT
    source.title,
    source.description,
    source.youtube_url,
    source.views,
    'PUBLISHED',
    NOW() - source.days_ago * INTERVAL '1 day',
    category.id,
    creator.id,
    track.id
FROM source
JOIN users creator
    ON creator.email = source.creator_email
JOIN categories category
    ON category.category_title = source.category_title
JOIN original_artists artist
    ON artist.music_brainz_id = source.artist_music_brainz_id
JOIN original_tracks track
    ON track.artist_key = encode(sha256(convert_to(artist.music_brainz_id::text, 'UTF8')), 'hex')
    AND track.normalized_title = source.normalized_title
WHERE NOT EXISTS (
    SELECT 1
    FROM covers cover
    WHERE cover.title = source.title
      AND cover.creator_id = creator.id
);

WITH demo_users AS (
    SELECT id, email
    FROM users
    WHERE email IN ('demo.alina@example.test', 'demo.boris@example.test')
), demo_covers AS (
    SELECT cover.id, cover.creator_id
    FROM covers cover
    WHERE cover.title LIKE '[Демо] %'
      AND cover.creator_id IN (SELECT id FROM demo_users)
)
INSERT INTO ratings (rating, cover_id, user_id)
SELECT
    demo_cover.id % 4 <> 0,
    demo_cover.id,
    CASE
        WHEN creator.email = 'demo.alina@example.test' THEN rater_boris.id
        ELSE rater_alina.id
    END
FROM demo_covers demo_cover
JOIN demo_users creator ON creator.id = demo_cover.creator_id
CROSS JOIN (SELECT id FROM demo_users WHERE email = 'demo.alina@example.test') rater_alina
CROSS JOIN (SELECT id FROM demo_users WHERE email = 'demo.boris@example.test') rater_boris
ON CONFLICT (user_id, cover_id) DO NOTHING;

UPDATE covers cover
SET likes = (
        SELECT COUNT(*)
        FROM ratings rating
        WHERE rating.cover_id = cover.id
          AND rating.rating = true
    ),
    dislikes = (
        SELECT COUNT(*)
        FROM ratings rating
        WHERE rating.cover_id = cover.id
          AND rating.rating = false
    )
WHERE cover.title LIKE '[Демо] %'
  AND cover.creator_id IN (
      SELECT id
      FROM users
      WHERE email IN ('demo.alina@example.test', 'demo.boris@example.test')
  );

COMMIT;
