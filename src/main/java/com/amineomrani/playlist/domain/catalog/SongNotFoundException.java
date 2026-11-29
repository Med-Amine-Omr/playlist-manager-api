package com.amineomrani.playlist.domain.catalog;

import com.amineomrani.playlist.domain.shared.NotFoundException;

public class SongNotFoundException extends NotFoundException {

	public SongNotFoundException(SongId id) {
		super("Song " + id + " not found !");
	}

}
