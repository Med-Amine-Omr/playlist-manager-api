package com.amineomrani.playlist.domain.catalog;

import java.time.Duration;
import java.time.Year;

import com.amineomrani.playlist.domain.shared.DomainValidationException;
import com.amineomrani.playlist.domain.shared.Guard;

import lombok.Getter;

@Getter
public class Song {

	private static final int MAX_TITLE_LENGTH = 200;
	private static final int MAX_ALBUM_LENGTH = 200;

	private SongId id;
	private String title;
	private Artist artist;
	private String album;
	private Genre genre;
	private Duration duration;
	private Bpm bpm;
	private Year releaseYear;

	public Song(SongId id, String title, Artist artist, String album, Genre genre, Duration duration, Bpm bpm,
			Year releaseYear) {
		this.id = Guard.notNull(id, "id");
		this.title = Guard.notBlank(title, "title", MAX_TITLE_LENGTH);
		this.artist = Guard.notNull(artist, "artist");
		this.album = Guard.notBlank(album, "album", MAX_ALBUM_LENGTH);
		this.genre = Guard.notNull(genre, "genre");
		this.duration = requirePositive(duration);
		this.bpm = Guard.notNull(bpm, "bpm");
		this.releaseYear = requireNotInFuture(releaseYear);
	}

	private static Duration requirePositive(Duration duration) {
		Guard.notNull(duration, "duration");
		if (duration.isZero() || duration.isNegative()) {
			throw new DomainValidationException("duration must be positive");
		}
		return duration;
	}

	private static Year requireNotInFuture(Year releaseYear) {
		Guard.notNull(releaseYear, "release year");
		if (releaseYear.isAfter(Year.now())) {
			throw new DomainValidationException("release year must not be in the future");
		}
		return releaseYear;
	}

	@Override
	public boolean equals(Object o) {
		return this == o || (o instanceof Song other && id.equals(other.id));
	}

	@Override
	public int hashCode() {
		return id.hashCode();
	}

	@Override
	public String toString() {
		return "Song[" + id + ", " + artist.name() + " - " + title + "]";
	}

}
