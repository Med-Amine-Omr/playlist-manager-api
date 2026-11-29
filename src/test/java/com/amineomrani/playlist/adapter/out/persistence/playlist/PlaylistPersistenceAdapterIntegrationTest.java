package com.amineomrani.playlist.adapter.out.persistence.playlist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.TestConstructor;

import com.amineomrani.playlist.TestcontainersConfiguration;
import com.amineomrani.playlist.application.port.out.PlaylistRepository;
import com.amineomrani.playlist.domain.playlist.Owner;
import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistDetails;
import com.amineomrani.playlist.domain.playlist.PlaylistSearchCriteria;
import com.amineomrani.playlist.domain.playlist.Visibility;
import com.amineomrani.playlist.domain.shared.PageQuery;

import lombok.RequiredArgsConstructor;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class PlaylistPersistenceAdapterIntegrationTest {

	private static final PageQuery FIRST_PAGE = new PageQuery(0, 20);

	private final PlaylistRepository playlistRepository;

	@Test
	void saves_and_reloads_a_playlist() {
		Playlist playlist = newPlaylist(uniqueOwner(), "Road trip", Visibility.PUBLIC);

		Playlist saved = playlistRepository.save(playlist);

		Playlist reloaded = playlistRepository.findById(saved.getId()).orElseThrow();
		assertThat(reloaded.getDetails().name()).isEqualTo("Road trip");
		assertThat(reloaded.getOwner()).isEqualTo(playlist.getOwner());
		assertThat(reloaded.getCreatedAt()).isEqualTo(playlist.getCreatedAt());
		assertThat(reloaded.getVersion()).isZero();
	}

	@Test
	void an_update_increments_the_version() {
		Playlist saved = playlistRepository.save(newPlaylist(uniqueOwner(), "Before", Visibility.PUBLIC));

		saved.updateDetails(new PlaylistDetails("After", null, Visibility.PRIVATE), now());
		Playlist updated = playlistRepository.save(saved);

		assertThat(updated.getVersion()).isEqualTo(1L);
		assertThat(playlistRepository.findById(saved.getId()).orElseThrow().getDetails().name()).isEqualTo("After");
	}

	@Test
	void a_stale_update_is_rejected_by_optimistic_locking() {
		Playlist saved = playlistRepository.save(newPlaylist(uniqueOwner(), "Shared", Visibility.PUBLIC));
		Playlist firstCopy = playlistRepository.findById(saved.getId()).orElseThrow();
		Playlist secondCopy = playlistRepository.findById(saved.getId()).orElseThrow();

		firstCopy.updateDetails(new PlaylistDetails("First writer", null, Visibility.PUBLIC), now());
		playlistRepository.save(firstCopy);

		secondCopy.updateDetails(new PlaylistDetails("Second writer", null, Visibility.PUBLIC), now());
		assertThatThrownBy(() -> playlistRepository.save(secondCopy))
				.isInstanceOf(OptimisticLockingFailureException.class);
	}

	@Test
	void filters_by_owner_and_visibility() {
		String owner = uniqueOwner();
		playlistRepository.save(newPlaylist(owner, "Public 1", Visibility.PUBLIC));
		playlistRepository.save(newPlaylist(owner, "Public 2", Visibility.PUBLIC));
		playlistRepository.save(newPlaylist(owner, "Private", Visibility.PRIVATE));

		assertThat(playlistRepository.search(PlaylistSearchCriteria.of(owner, null), FIRST_PAGE).totalElements())
				.isEqualTo(3);
		assertThat(playlistRepository.search(PlaylistSearchCriteria.of(owner, Visibility.PUBLIC), FIRST_PAGE)
				.totalElements()).isEqualTo(2);
	}

	@Test
	void deletes_a_playlist() {
		Playlist saved = playlistRepository.save(newPlaylist(uniqueOwner(), "To delete", Visibility.PUBLIC));

		playlistRepository.delete(saved.getId());

		assertThat(playlistRepository.findById(saved.getId())).isEmpty();
	}

	private static Playlist newPlaylist(String owner, String name, Visibility visibility) {
		return Playlist.create(new PlaylistDetails(name, null, visibility), new Owner(owner), now());
	}

	private static String uniqueOwner() {
		return "user-" + UUID.randomUUID().toString().substring(0, 8);
	}

	private static Instant now() {
		return Instant.now().truncatedTo(ChronoUnit.MICROS);
	}

}
