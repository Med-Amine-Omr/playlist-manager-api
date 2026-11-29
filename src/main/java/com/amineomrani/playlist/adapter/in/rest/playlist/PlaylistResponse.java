package com.amineomrani.playlist.adapter.in.rest.playlist;

import java.time.Instant;
import java.util.UUID;

import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.Visibility;

public record PlaylistResponse(UUID id, String name, String description, String owner, Visibility visibility,
		Instant createdAt, Instant updatedAt, int trackCount, long totalDurationSeconds) {

	public static PlaylistResponse from(Playlist playlist) {
		return new PlaylistResponse(playlist.getId().value(), playlist.getDetails().name(),
				playlist.getDetails().description(), playlist.getOwner().username(), playlist.getDetails().visibility(),
				playlist.getCreatedAt(), playlist.getUpdatedAt(), playlist.trackCount(),
				playlist.totalDuration().toSeconds());
	}

}
