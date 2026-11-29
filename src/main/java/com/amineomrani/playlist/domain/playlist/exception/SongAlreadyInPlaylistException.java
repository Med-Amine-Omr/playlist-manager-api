package com.amineomrani.playlist.domain.playlist.exception;

import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.playlist.PlaylistId;
import com.amineomrani.playlist.domain.shared.ConflictException;

public class SongAlreadyInPlaylistException extends ConflictException {

	public SongAlreadyInPlaylistException(PlaylistId playlistId, SongId songId) {
		super("Song " + songId + " is already in playlist " + playlistId);
	}

}
