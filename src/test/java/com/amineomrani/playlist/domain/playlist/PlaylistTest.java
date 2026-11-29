package com.amineomrani.playlist.domain.playlist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.amineomrani.playlist.domain.catalog.Genre;
import com.amineomrani.playlist.domain.catalog.SongFixtures;
import com.amineomrani.playlist.domain.shared.DomainValidationException;

public class PlaylistTest {

	private static final Instant CREATION = Instant.parse("2026-11-29T10:00:00Z");
	private static final Owner OWNER = new Owner("amine");
	private static final PlaylistDetails DETAILS = new PlaylistDetails("Road trip", "Songs for the highway",
			Visibility.PUBLIC);

	@Test
	void a_new_playlist_is_empty_with_identical_timestamps() {
		Playlist playlist = Playlist.create(DETAILS, OWNER, CREATION);

		assertThat(playlist.getId()).isNotNull();
		assertThat(playlist.getCreatedAt()).isEqualTo(CREATION);
		assertThat(playlist.getUpdatedAt()).isEqualTo(CREATION);
		assertThat(playlist.trackCount()).isZero();
		assertThat(playlist.totalDuration()).isEqualTo(Duration.ZERO);
		assertThat(playlist.getVersion()).isNull();
	}

	@Test
	void two_created_playlists_have_different_ids() {
		assertThat(Playlist.create(DETAILS, OWNER, CREATION)).isNotEqualTo(Playlist.create(DETAILS, OWNER, CREATION));
	}

	@Test
	void updating_details_changes_metadata_and_updated_at_only() {
		Playlist playlist = Playlist.create(DETAILS, OWNER, CREATION);
		Instant later = CREATION.plusSeconds(60);
		PlaylistDetails newDetails = new PlaylistDetails("Chill", null, Visibility.PRIVATE);

		playlist.updateDetails(newDetails, later);

		assertThat(playlist.getDetails().name()).isEqualTo("Chill");
		assertThat(playlist.getDetails().description()).isNull();
		assertThat(playlist.getDetails().visibility()).isEqualTo(Visibility.PRIVATE);
		assertThat(playlist.getUpdatedAt()).isEqualTo(later);
		assertThat(playlist.getCreatedAt()).isEqualTo(CREATION);
		assertThat(playlist.getOwner()).isEqualTo(OWNER);
	}

	@Test
	void cannot_be_modified_before_its_creation() {
		Playlist playlist = Playlist.create(DETAILS, OWNER, CREATION);

		assertThatThrownBy(() -> playlist.updateDetails(DETAILS, CREATION.minusSeconds(1)))
				.isInstanceOf(DomainValidationException.class);
	}

	@Test
	void computes_track_count_and_total_duration_from_entries() {
		var first = new PlaylistEntry(SongFixtures.aSong("A", "Artist 1", Genre.ROCK), CREATION);
		var second = new PlaylistEntry(SongFixtures.aSong("B", "Artist 2", Genre.POP), CREATION);

		Playlist playlist = Playlist.restore(PlaylistId.newId(), DETAILS, OWNER, CREATION, CREATION,
				List.of(first, second), 0L);

		assertThat(playlist.trackCount()).isEqualTo(2);
		assertThat(playlist.totalDuration()).isEqualTo(Duration.ofSeconds(480));
	}

	@Test
	void entries_cannot_be_modified_from_outside() {
		Playlist playlist = Playlist.create(DETAILS, OWNER, CREATION);
		var entry = new PlaylistEntry(SongFixtures.aSong(), CREATION);

		assertThatThrownBy(() -> playlist.entries().add(entry)).isInstanceOf(UnsupportedOperationException.class);
	}

}
