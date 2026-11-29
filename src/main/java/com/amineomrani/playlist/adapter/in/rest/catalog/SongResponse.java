package com.amineomrani.playlist.adapter.in.rest.catalog;

import java.util.UUID;

import com.amineomrani.playlist.domain.catalog.Genre;
import com.amineomrani.playlist.domain.catalog.Song;

public record SongResponse(UUID id, String title, String artist, String album, Genre genre, long durationSeconds,
		int bpm, int releaseYear) {

	public static SongResponse from(Song song) {
		return new SongResponse(song.getId().value(), song.getTitle(), song.getArtist().name(), song.getAlbum(),
				song.getGenre(), song.getDuration().toSeconds(), song.getBpm().value(),
				song.getReleaseYear().getValue());
	}

}
