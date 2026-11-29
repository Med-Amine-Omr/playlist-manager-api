package com.amineomrani.playlist.domain.playlist.exception;

import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.playlist.PlaylistId;
import com.amineomrani.playlist.domain.shared.NotFoundException;

public class SongNotInPlaylistException extends NotFoundException {

	public SongNotInPlaylistException(PlaylistId playlistId, SongId songId) {
		super("Song " + songId + " is not in playlist " + playlistId);
	}

}
