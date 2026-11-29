package com.amineomrani.playlist.domain.playlist;

import com.amineomrani.playlist.domain.shared.NotFoundException;

public class PlaylistNotFoundException extends NotFoundException {

	public PlaylistNotFoundException(PlaylistId id) {
		super("Playlist " + id + " not found");
	}

}
