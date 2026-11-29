package com.amineomrani.playlist.domain.catalog;

import com.amineomrani.playlist.domain.shared.Guard;

public record Artist(String name) {
	
	private static final int MAX_LENGTH = 150;
	
	public Artist {
		name = Guard.notBlank(name, "artist", 	MAX_LENGTH);
	}
	
}
