package com.amineomrani.playlist.domain.playlist.exception;

import com.amineomrani.playlist.domain.playlist.PlaylistId;
import com.amineomrani.playlist.domain.shared.NotFoundException;

public class PlaylistNotFoundException extends NotFoundException {

	public PlaylistNotFoundException(PlaylistId id) {
		super("Playlist " + id + " not found");
	}

}
