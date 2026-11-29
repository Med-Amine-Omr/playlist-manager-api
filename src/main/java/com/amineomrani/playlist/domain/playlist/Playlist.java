package com.amineomrani.playlist.domain.playlist;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.amineomrani.playlist.domain.shared.DomainValidationException;
import com.amineomrani.playlist.domain.shared.Guard;

import lombok.Getter;

@Getter
public class Playlist {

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
