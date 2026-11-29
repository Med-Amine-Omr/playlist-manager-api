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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.amineomrani.playlist.application.port.out.PlaylistRepository;
import com.amineomrani.playlist.domain.playlist.Owner;
import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistDetails;
import com.amineomrani.playlist.domain.playlist.PlaylistId;
import com.amineomrani.playlist.domain.playlist.Visibility;
import com.amineomrani.playlist.domain.playlist.exception.PlaylistNotFoundException;

@ExtendWith(MockitoExtension.class)
public class PlaylistServiceTest {

	private static final Instant NOW = Instant.parse("2026-11-29T10:00:00Z");
	private static final Owner OWNER = new Owner("amine");
	private static final PlaylistDetails DETAILS = new PlaylistDetails("Road trip", null, Visibility.PUBLIC);

	@Mock
	private PlaylistRepository playlistRepository;

	private PlaylistService playlistService;

	@BeforeEach
	void setUp() {
		playlistService = new PlaylistService(playlistRepository, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@Test
	void creates_and_saves_a_playlist_stamped_with_the_current_time() {
		when(playlistRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

		Playlist created = playlistService.create(DETAILS, OWNER);

		assertThat(created.getOwner()).isEqualTo(OWNER);
		assertThat(created.getCreatedAt()).isEqualTo(NOW);
		verify(playlistRepository).save(created);
	}

	@Test
	void updates_details_and_stamps_updated_at() {
		Instant creation = NOW.minusSeconds(3600);
		Playlist existing = Playlist.create(DETAILS, OWNER, creation);
		when(playlistRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
		when(playlistRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

		Playlist updated = playlistService.update(existing.getId(),
				new PlaylistDetails("Renamed", "New description", Visibility.PRIVATE));

		assertThat(updated.getDetails().name()).isEqualTo("Renamed");
		assertThat(updated.getUpdatedAt()).isEqualTo(NOW);
		assertThat(updated.getCreatedAt()).isEqualTo(creation);
	}

	@Test
	void update_of_an_unknown_playlist_throws_not_found() {
		PlaylistId unknown = PlaylistId.newId();
		when(playlistRepository.findById(unknown)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> playlistService.update(unknown, DETAILS)).isInstanceOf(PlaylistNotFoundException.class);
		verify(playlistRepository, never()).save(any());
	}

	@Test
	void delete_of_an_unknown_playlist_throws_not_found_and_deletes_nothing() {
		PlaylistId unknown = PlaylistId.newId();
		when(playlistRepository.findById(unknown)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> playlistService.delete(unknown)).isInstanceOf(PlaylistNotFoundException.class);
		verify(playlistRepository, never()).delete(any());
	}

}
