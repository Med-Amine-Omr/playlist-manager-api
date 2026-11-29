package com.amineomrani.playlist.domain.playlist;

import java.util.UUID;

import com.amineomrani.playlist.domain.shared.Guard;

public record PlaylistId(UUID value) {

	public PlaylistId {
		Guard.notNull(value, "playlist id");
	}

	public static PlaylistId newId() {
		return new PlaylistId(UUID.randomUUID());
	}

	@Override
	public String toString() {
		return value.toString();
	}

}
