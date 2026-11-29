CREATE TABLE playlist_entries (
    playlist_id UUID        NOT NULL,
    position    INTEGER     NOT NULL,
    song_id     UUID        NOT NULL,
    added_at    TIMESTAMPTZ NOT NULL,
    CONSTRAINT pk_playlist_entries          PRIMARY KEY (playlist_id, position),
    CONSTRAINT fk_playlist_entries_playlist FOREIGN KEY (playlist_id)
        REFERENCES playlists (id) ON DELETE CASCADE,
    CONSTRAINT fk_playlist_entries_song     FOREIGN KEY (song_id)
        REFERENCES songs (id),
    CONSTRAINT uk_playlist_entries_song     UNIQUE (playlist_id, song_id)
        DEFERRABLE INITIALLY DEFERRED,
    CONSTRAINT ck_playlist_entries_position CHECK (position >= 0)
);

CREATE INDEX idx_playlist_entries_song ON playlist_entries (song_id);