package com.amineomrani.playlist.domain.playlist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.amineomrani.playlist.domain.catalog.Genre;
import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.catalog.SongFixtures;
import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.playlist.exception.PlaylistFullException;
import com.amineomrani.playlist.domain.playlist.exception.SongAlreadyInPlaylistException;
import com.amineomrani.playlist.domain.playlist.exception.SongNotInPlaylistException;
import com.amineomrani.playlist.domain.shared.DomainValidationException;

public class PlaylistTracksTest {

	private static final Instant CREATION = Instant.parse("2026-11-29T10:00:00Z");
	private static final Instant LATER = CREATION.plusSeconds(60);
	private static final Owner OWNER = new Owner("amine");
	private static final PlaylistDetails DETAILS = new PlaylistDetails("Mix", null, Visibility.PUBLIC);

	@Test
	void adds_songs_at_the_end_and_stamps_the_modification() {
		Playlist playlist = Playlist.create(DETAILS, OWNER, CREATION);

		playlist.addSong(song("A"), LATER);
		playlist.addSong(song("B"), LATER);

		assertThat(titles(playlist)).containsExactly("A", "B");
		assertThat(playlist.entries().getFirst().addedAt()).isEqualTo(LATER);
		assertThat(playlist.getUpdatedAt()).isEqualTo(LATER);
	}

	@Test
	void rejects_a_song_already_in_the_playlist() {
		Playlist playlist = Playlist.create(DETAILS, OWNER, CREATION);
		Song song = song("A");
		playlist.addSong(song, LATER);

		assertThatThrownBy(() -> playlist.addSong(song, LATER)).isInstanceOf(SongAlreadyInPlaylistException.class);
		assertThat(playlist.trackCount()).isEqualTo(1);
	}

	@Test
	void rejects_a_song_when_the_playlist_is_full() {
		Playlist playlist = Playlist.create(DETAILS, OWNER, CREATION);
		for (int i = 0; i < Playlist.MAX_TRACKS; i++) {
			playlist.addSong(song("Track " + i), LATER);
		}

		assertThatThrownBy(() -> playlist.addSong(song("One too many"), LATER))
				.isInstanceOf(PlaylistFullException.class);
	}

	@Test
	void removes_a_song_and_closes_the_gap() {
		Playlist playlist = playlistWith("A", "B", "C");
		SongId middle = playlist.entries().get(1).song().getId();

		playlist.removeSong(middle, LATER);

		assertThat(titles(playlist)).containsExactly("A", "C");
		assertThat(playlist.getUpdatedAt()).isEqualTo(LATER);
	}

	@Test
	void rejects_removing_a_song_that_is_not_in_the_playlist() {
		Playlist playlist = playlistWith("A");

		assertThatThrownBy(() -> playlist.removeSong(new SongId(UUID.randomUUID()), LATER))
				.isInstanceOf(SongNotInPlaylistException.class);
	}

	@ParameterizedTest(name = "move {0} -> {1} gives {2}")
	@CsvSource({ "0, 2, B C A D", "2, 0, C A B D", "3, 0, D A B C", "0, 3, B C D A", "1, 2, A C B D" })
	void moves_a_song_and_shifts_the_others(int from, int to, String expected) {
		Playlist playlist = playlistWith("A", "B", "C", "D");

		playlist.moveSong(from, to, LATER);

		assertThat(titles(playlist)).containsExactlyElementsOf(Arrays.asList(expected.split(" ")));
		assertThat(playlist.getUpdatedAt()).isEqualTo(LATER);
	}

	@Test
	void moving_to_the_same_position_changes_nothing() {
		Playlist playlist = playlistWith("A", "B");

		playlist.moveSong(1, 1, LATER);

		assertThat(titles(playlist)).containsExactly("A", "B");
		assertThat(playlist.getUpdatedAt()).isEqualTo(CREATION);
	}

	@ParameterizedTest
	@CsvSource({ "-1, 0", "0, 3", "3, 0", "0, -1" })
	void rejects_positions_out_of_bounds(int from, int to) {
		Playlist playlist = playlistWith("A", "B", "C");

		assertThatThrownBy(() -> playlist.moveSong(from, to, LATER)).isInstanceOf(DomainValidationException.class);
		assertThat(titles(playlist)).containsExactly("A", "B", "C");
	}

	@Test
	void rejects_moving_in_an_empty_playlist() {
		Playlist playlist = Playlist.create(DETAILS, OWNER, CREATION);

		assertThatThrownBy(() -> playlist.moveSong(0, 0, LATER)).isInstanceOf(DomainValidationException.class)
				.hasMessageContaining("empty");
	}

	private static Playlist playlistWith(String... titles) {
		List<PlaylistEntry> entries = Arrays.stream(titles).map(title -> new PlaylistEntry(song(title), CREATION))
				.toList();
		return Playlist.restore(PlaylistId.newId(), DETAILS, OWNER, CREATION, CREATION, entries, 0L);
	}

	private static Song song(String title) {
		return SongFixtures.aSong(title, "Artist " + title, Genre.POP);
	}

	private static List<String> titles(Playlist playlist) {
		return playlist.entries().stream().map(entry -> entry.song().getTitle()).toList();
	}

}
