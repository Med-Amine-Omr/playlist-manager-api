package com.amineomrani.playlist.domain.catalog;

import java.time.Duration;
import java.time.Year;
import java.util.UUID;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public class SongFixtures {
	
	public static Song aSong() {
		return aSong("Billie Jean", "Michael Jackson", Genre.POP);
	}

	public static Song aSong(String title, String artist, Genre genre) {
		return new Song(
				new SongId(UUID.randomUUID()),
				title,
                new Artist(artist),
                "Some Album",
                genre,
                Duration.ofSeconds(240),
                new Bpm(120),
                Year.of(2000));
	}

}
