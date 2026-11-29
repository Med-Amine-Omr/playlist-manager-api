CREATE TABLE songs (
    id               UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    title            VARCHAR(200) NOT NULL,
    artist           VARCHAR(150) NOT NULL,
    album            VARCHAR(200) NOT NULL,
    genre            VARCHAR(30)  NOT NULL,
    duration_seconds INTEGER      NOT NULL,
    bpm              INTEGER      NOT NULL,
    release_year     INTEGER      NOT NULL,
    CONSTRAINT uk_songs_title_artist UNIQUE (title, artist),
    CONSTRAINT ck_songs_duration     CHECK (duration_seconds > 0),
    CONSTRAINT ck_songs_bpm          CHECK (bpm BETWEEN 20 AND 300)
);

CREATE INDEX idx_songs_genre  ON songs (genre);
CREATE INDEX idx_songs_artist ON songs (artist);