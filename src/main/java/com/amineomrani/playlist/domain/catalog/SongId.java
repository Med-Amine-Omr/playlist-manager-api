package com.amineomrani.playlist.domain.catalog;

import java.util.UUID;

import com.amineomrani.playlist.domain.shared.Guard;

public record SongId(UUID value) {
	
	public SongId {
		Guard.notNull(value, "Song id");
	}
	
	@Override
	public String toString() {
		return value.toString();
	}

}
