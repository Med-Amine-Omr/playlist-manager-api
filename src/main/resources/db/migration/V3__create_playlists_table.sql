CREATE TABLE playlists (
    id          UUID         PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    owner       VARCHAR(50)  NOT NULL,
    visibility  VARCHAR(10)  NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL,
    updated_at  TIMESTAMPTZ  NOT NULL,
    version     BIGINT       NOT NULL,
    CONSTRAINT ck_playlists_visibility CHECK (visibility IN ('PUBLIC', 'PRIVATE')),
    CONSTRAINT ck_playlists_dates      CHECK (updated_at >= created_at)
);

CREATE INDEX idx_playlists_owner ON playlists (owner);
CREATE INDEX idx_playlists_updated_at ON playlists (updated_at DESC);