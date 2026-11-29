package com.amineomrani.playlist.adapter.out.persistence.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestConstructor;

import com.amineomrani.playlist.TestcontainersConfiguration;
import com.amineomrani.playlist.application.port.out.SongRepository;
import com.amineomrani.playlist.domain.catalog.Genre;
import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.catalog.SongSearchCriteria;
import com.amineomrani.playlist.domain.shared.PageQuery;
import com.amineomrani.playlist.domain.shared.PageResult;

import lombok.RequiredArgsConstructor;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class SongPersistenceAdapterIntegrationTest {

	private static final int CATALOG_SIZE = 60;
	private static final PageQuery FIRST_PAGE = new PageQuery(0, 100);

	private final SongRepository songRepository;

	@Test
	void returns_the_whole_demo_catalog_without_criteria() {
		PageResult<Song> result = songRepository.search(SongSearchCriteria.all(), FIRST_PAGE);

		assertThat(result.totalElements()).isEqualTo(CATALOG_SIZE);
	}

	@Test
	void filters_by_genre() {
		PageResult<Song> result = songRepository.search(new SongSearchCriteria(null, Genre.JAZZ), FIRST_PAGE);

		assertThat(result.totalElements()).isEqualTo(6);
		assertThat(result.content()).allMatch(song -> song.getGenre() == Genre.JAZZ);
	}

	@Test
	void text_search_is_case_insensitive_and_matches_the_artist() {
		PageResult<Song> result = songRepository.search(new SongSearchCriteria("QUEEN", null), FIRST_PAGE);

		assertThat(result.content()).hasSize(3).allMatch(song -> song.getArtist().name().equals("Queen"));
	}

	@Test
	void text_search_matches_the_album() {
		PageResult<Song> result = songRepository.search(new SongSearchCriteria("nevermind", null), FIRST_PAGE);

		assertThat(result.totalElements()).isEqualTo(3);
	}

	@Test
	void like_wildcards_in_user_input_are_matched_literally() {
		PageResult<Song> result = songRepository.search(new SongSearchCriteria("%", null), FIRST_PAGE);

		assertThat(result.totalElements()).isZero();
	}

	@Test
	void paginates_results() {
		PageResult<Song> result = songRepository.search(SongSearchCriteria.all(), new PageQuery(0, 10));

		assertThat(result.content()).hasSize(10);
		assertThat(result.totalPages()).isEqualTo(6);
	}

	@Test
	void finds_a_song_by_id() {
		Song any = songRepository.search(SongSearchCriteria.all(), new PageQuery(0, 1)).content().getFirst();

		assertThat(songRepository.findById(any.getId())).contains(any);
	}

	@Test
	void returns_empty_for_an_unknown_id() {
		assertThat(songRepository.findById(new SongId(UUID.randomUUID()))).isEmpty();
	}

}
