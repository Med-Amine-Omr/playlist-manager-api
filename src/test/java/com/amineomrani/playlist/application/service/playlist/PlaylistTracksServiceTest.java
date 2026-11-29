package com.amineomrani.playlist.application.service.playlist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.amineomrani.playlist.application.port.out.PlaylistRepository;
import com.amineomrani.playlist.application.port.out.SongRepository;
import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.catalog.SongFixtures;
import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.catalog.SongNotFoundException;
import com.amineomrani.playlist.domain.playlist.Owner;
import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistDetails;
import com.amineomrani.playlist.domain.playlist.PlaylistId;
import com.amineomrani.playlist.domain.playlist.Visibility;
import com.amineomrani.playlist.domain.playlist.exception.PlaylistNotFoundException;

@ExtendWith(MockitoExtension.class)
public class PlaylistTracksServiceTest {

	private static final Instant NOW = Instant.parse("2026-11-29T10:00:00Z");

	@Mock
	private PlaylistRepository playlistRepository;

	@Mock
	private SongRepository songRepository;

	private PlaylistTracksService service;

	@BeforeEach
	void setUp() {
		service = new PlaylistTracksService(playlistRepository, songRepository, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void adds_an_existing_song_and_saves_the_playlist() {
		Playlist playlist = emptyPlaylist();
		Song song = SongFixtures.aSong();
		when(playlistRepository.findById(playlist.getId())).thenReturn(Optional.of(playlist));
		when(songRepository.findById(song.getId())).thenReturn(Optional.of(song));
		when(playlistRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

		Playlist result = service.addSong(playlist.getId(), song.getId());

		assertThat(result.contains(song.getId())).isTrue();
		assertThat(result.entries().getFirst().addedAt()).isEqualTo(NOW);
	}

	@Test
	void rejects_an_unknown_song_without_saving() {
		Playlist playlist = emptyPlaylist();
		SongId unknown = new SongId(UUID.randomUUID());
		when(playlistRepository.findById(playlist.getId())).thenReturn(Optional.of(playlist));
		when(songRepository.findById(unknown)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.addSong(playlist.getId(), unknown)).isInstanceOf(SongNotFoundException.class);
		verify(playlistRepository, never()).save(any());
	}

	@Test
	void rejects_an_unknown_playlist() {
		PlaylistId unknown = PlaylistId.newId();
		when(playlistRepository.findById(unknown)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.moveSong(unknown, 0, 1)).isInstanceOf(PlaylistNotFoundException.class);
	}

	private static Playlist emptyPlaylist() {
		return Playlist.create(new PlaylistDetails("Mix", null, Visibility.PUBLIC), new Owner("amine"),
				NOW.minusSeconds(60));
	}

}
