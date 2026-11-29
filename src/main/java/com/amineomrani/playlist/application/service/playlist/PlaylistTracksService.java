package com.amineomrani.playlist.application.service.playlist;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import com.amineomrani.playlist.application.port.in.playlist.AddSongToPlaylistUseCase;
import com.amineomrani.playlist.application.port.in.playlist.MoveSongInPlaylistUseCase;
import com.amineomrani.playlist.application.port.in.playlist.RemoveSongFromPlaylistUseCase;
import com.amineomrani.playlist.application.port.out.PlaylistRepository;
import com.amineomrani.playlist.application.port.out.SongRepository;
import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.catalog.SongNotFoundException;
import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistId;
import com.amineomrani.playlist.domain.playlist.exception.PlaylistNotFoundException;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PlaylistTracksService
		implements AddSongToPlaylistUseCase, RemoveSongFromPlaylistUseCase, MoveSongInPlaylistUseCase {

	private final PlaylistRepository playlistRepository;
	private final SongRepository songRepository;
	private final Clock clock;

	@Override
	public Playlist addSong(PlaylistId playlistId, SongId songId) {
		Playlist playlist = loadPlaylist(playlistId);
		Song song = songRepository.findById(songId).orElseThrow(() -> new SongNotFoundException(songId));
		playlist.addSong(song, now());
		return playlistRepository.save(playlist);
	}

	@Override
	public Playlist removeSong(PlaylistId playlistId, SongId songId) {
		Playlist playlist = loadPlaylist(playlistId);
		playlist.removeSong(songId, now());
		return playlistRepository.save(playlist);
	}

	@Override
	public Playlist moveSong(PlaylistId playlistId, int fromPosition, int toPosition) {
		Playlist playlist = loadPlaylist(playlistId);
		playlist.moveSong(fromPosition, toPosition, now());
		return playlistRepository.save(playlist);
	}

	private Playlist loadPlaylist(PlaylistId id) {
		return playlistRepository.findById(id).orElseThrow(() -> new PlaylistNotFoundException(id));
	}

	private Instant now() {
		return clock.instant().truncatedTo(ChronoUnit.MICROS);
	}

}
