package com.amineomrani.playlist.adapter.out.persistence.playlist;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.NoArgsConstructor;

@Embeddable
@NoArgsConstructor
public class PlaylistEntryEmbeddable {

	@Column(name = "song_id", nullable = false)
	private UUID songId;

	@Column(name = "added_at", nullable = false)
	private Instant addedAt;

	PlaylistEntryEmbeddable(UUID songId, Instant addedAt) {
		this.songId = songId;
		this.addedAt = addedAt;
	}

	public UUID getSongId() {
		return songId;
	}

	public Instant getAddedAt() {
		return addedAt;
	}

	@Override
	public boolean equals(Object o) {
		return this == o || (o instanceof PlaylistEntryEmbeddable other && songId.equals(other.songId)
				&& addedAt.equals(other.addedAt));
	}

	@Override
	public int hashCode() {
		return Objects.hash(songId, addedAt);
	}

}
