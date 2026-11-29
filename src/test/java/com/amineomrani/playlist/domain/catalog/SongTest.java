package com.amineomrani.playlist.domain.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Year;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.amineomrani.playlist.domain.shared.DomainValidationException;

public class SongTest {

	private static final SongId ID = new SongId(UUID.randomUUID());
	private static final Artist ARTIST = new Artist("Queen");
	private static final Bpm BPM = new Bpm(120);

	@Test
	void creates_a_valid_song_and_strips_texts() {
		Song song = new Song(ID, "  Bohemian Rhapsody  ", ARTIST, " A Night at the Opera ", Genre.ROCK,
				Duration.ofSeconds(355), BPM, Year.of(1975));

		assertThat(song.getTitle()).isEqualTo("Bohemian Rhapsody");
		assertThat(song.getAlbum()).isEqualTo("A Night at the Opera");
		assertThat(song.getGenre()).isEqualTo(Genre.ROCK);
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = "   ")
	void rejects_blank_title(String title) {
		assertThatThrownBy(
				() -> new Song(ID, title, ARTIST, "Album", Genre.ROCK, Duration.ofSeconds(200), BPM, Year.of(1975)))
				.isInstanceOf(DomainValidationException.class).hasMessageContaining("title");
	}

	@Test
	void rejects_too_long_title() {
		String tooLong = "x".repeat(201);

		assertThatThrownBy(
				() -> new Song(ID, tooLong, ARTIST, "Album", Genre.ROCK, Duration.ofSeconds(200), BPM, Year.of(1975)))
				.isInstanceOf(DomainValidationException.class).hasMessageContaining("200");
	}

	@ParameterizedTest
	@ValueSource(longs = { 0, -1 })
	void rejects_non_positive_duration(long seconds) {
		assertThatThrownBy(() -> new Song(ID, "Title", ARTIST, "Album", Genre.ROCK, Duration.ofSeconds(seconds), BPM,
				Year.of(1975))).isInstanceOf(DomainValidationException.class).hasMessageContaining("duration");
	}

	@Test
	void rejects_release_year_in_the_future() {
		Year nextYear = Year.now().plusYears(1);

		assertThatThrownBy(
				() -> new Song(ID, "Title", ARTIST, "Album", Genre.ROCK, Duration.ofSeconds(200), BPM, nextYear))
				.isInstanceOf(DomainValidationException.class).hasMessageContaining("future");
	}

	@Test
	void songs_with_the_same_id_are_equal_whatever_their_attributes() {
		Song original = new Song(ID, "Title A", ARTIST, "Album", Genre.ROCK, Duration.ofSeconds(200), BPM,
				Year.of(1975));
		Song sameId = new Song(ID, "Title B", new Artist("Other"), "Other album", Genre.JAZZ, Duration.ofSeconds(300),
				new Bpm(90), Year.of(1990));

		assertThat(original).isEqualTo(sameId).hasSameHashCodeAs(sameId);
	}

}
