package com.amineomrani.playlist.domain.playlist;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.playlist.exception.PlaylistFullException;
import com.amineomrani.playlist.domain.playlist.exception.SongAlreadyInPlaylistException;
import com.amineomrani.playlist.domain.playlist.exception.SongNotInPlaylistException;
import com.amineomrani.playlist.domain.shared.DomainValidationException;
import com.amineomrani.playlist.domain.shared.Guard;

import lombok.Getter;

@Getter
public class Playlist {

	public static final int MAX_TRACKS = 500;

	private PlaylistId id;
	private Owner owner;
	private Instant createdAt;
	private List<PlaylistEntry> entries;
	private Long version;
	private PlaylistDetails details;
	private Instant updatedAt;

	private Playlist(PlaylistId id, PlaylistDetails details, Owner owner, Instant createdAt, Instant updatedAt,
			List<PlaylistEntry> entries, Long version) {
		this.id = Guard.notNull(id, "id");
		this.details = Guard.notNull(details, "details");
		this.owner = Guard.notNull(owner, "owner");
		this.createdAt = Guard.notNull(createdAt, "created at");
		this.updatedAt = Guard.notNull(updatedAt, "updated at");
		this.entries = new ArrayList<>(Guard.notNull(entries, "entries"));
		this.version = version;
	}

	public static Playlist create(PlaylistDetails details, Owner owner, Instant now) {
		return new Playlist(PlaylistId.newId(), details, owner, now, now, List.of(), null);
	}

	public static Playlist restore(PlaylistId id, PlaylistDetails details, Owner owner, Instant createdAt,
			Instant updatedAt, List<PlaylistEntry> entries, Long version) {
		return new Playlist(id, details, owner, createdAt, updatedAt, entries, version);
	}

	public void updateDetails(PlaylistDetails newDetails, Instant now) {
		this.details = Guard.notNull(newDetails, "details");
		touch(now);
	}

	public void addSong(Song song, Instant now) {
		Guard.notNull(song, "song");
		if (contains(song.getId())) {
			throw new SongAlreadyInPlaylistException(id, song.getId());
		}
		if (entries.size() >= MAX_TRACKS) {
			throw new PlaylistFullException(id, MAX_TRACKS);
		}
		entries.add(new PlaylistEntry(song, now));
		touch(now);
	}

	public void removeSong(SongId songId, Instant now) {
		Guard.notNull(songId, "song id");
		boolean removed = entries.removeIf(entry -> entry.song().getId().equals(songId));
		if (!removed) {
			throw new SongNotInPlaylistException(id, songId);
		}
		touch(now);
	}

	public void moveSong(int fromPosition, int toPosition, Instant now) {
		checkPosition(fromPosition, "from position");
		checkPosition(toPosition, "to position");
		if (fromPosition == toPosition) {
			return;
		}
		PlaylistEntry moved = entries.remove(fromPosition);
		entries.add(toPosition, moved);
		touch(now);
	}

	public boolean contains(SongId songId) {
		return entries.stream().anyMatch(entry -> entry.song().getId().equals(songId));
	}

	private void checkPosition(int position, String label) {
		if (entries.isEmpty()) {
			throw new DomainValidationException("the playlist is empty, nothing to move");
		}
		if (position < 0 || position >= entries.size()) {
			throw new DomainValidationException(
					label + " must be between 0 and " + (entries.size() - 1) + ", got " + position);
		}
	}

	private void touch(Instant now) {
		Guard.notNull(now, "now");
		if (now.isBefore(createdAt)) {
			throw new DomainValidationException("a playlist cannot be modified before its creation");
		}
		this.updatedAt = now;
	}

	public Duration totalDuration() {
		return entries.stream().map(entry -> entry.song().getDuration()).reduce(Duration.ZERO, Duration::plus);
	}

	public int trackCount() {
		return entries.size();
	}

	public List<PlaylistEntry> entries() {
		return Collections.unmodifiableList(entries);
	}

	@Override
	public boolean equals(Object o) {
		return this == o || (o instanceof Playlist other && id.equals(other.id));
	}

	@Override
	public int hashCode() {
		return id.hashCode();
	}

	@Override
	public String toString() {
		return "Playlist[" + id + ", " + details.name() + ", " + entries.size() + " tracks]";
	}

}
