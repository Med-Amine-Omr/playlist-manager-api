package com.amineomrani.playlist.domain.playlist.exception;

import com.amineomrani.playlist.domain.playlist.PlaylistId;
import com.amineomrani.playlist.domain.shared.ConflictException;

public class PlaylistFullException extends ConflictException {

    public PlaylistFullException(PlaylistId playlistId, int maxTracks) {
        super("Playlist " + playlistId + " already contains the maximum of " + maxTracks + " tracks");
    }

}
