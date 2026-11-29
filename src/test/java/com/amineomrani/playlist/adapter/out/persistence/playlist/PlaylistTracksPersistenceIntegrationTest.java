package com.amineomrani.playlist.adapter.out.persistence.playlist;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestConstructor;

import com.amineomrani.playlist.TestcontainersConfiguration;
import com.amineomrani.playlist.application.port.out.PlaylistRepository;
import com.amineomrani.playlist.application.port.out.SongRepository;
import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.catalog.SongSearchCriteria;
import com.amineomrani.playlist.domain.playlist.Owner;
import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistDetails;
import com.amineomrani.playlist.domain.playlist.Visibility;
import com.amineomrani.playlist.domain.shared.PageQuery;

import lombok.RequiredArgsConstructor;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class PlaylistTracksPersistenceIntegrationTest {

    private final PlaylistRepository playlistRepository;

    private final SongRepository songRepository;

    @Test
    void persists_tracks_in_order() {
        List<Song> songs = catalogSongs(3);
        Playlist playlist = newPlaylist();
        songs.forEach(song -> playlist.addSong(song, now()));

        Playlist saved = playlistRepository.save(playlist);

        Playlist reloaded = playlistRepository.findById(saved.getId()).orElseThrow();
        assertThat(songIds(reloaded)).containsExactlyElementsOf(ids(songs));
        assertThat(reloaded.totalDuration())
                .isEqualTo(songs.stream().map(Song::getDuration).reduce(java.time.Duration.ZERO, java.time.Duration::plus));
    }

    @Test
    void persists_a_reordering_thanks_to_the_deferred_unique_constraint() {
        List<Song> songs = catalogSongs(3);
        Playlist playlist = newPlaylist();
        songs.forEach(song -> playlist.addSong(song, now()));
        Playlist saved = playlistRepository.save(playlist);

        Playlist toReorder = playlistRepository.findById(saved.getId()).orElseThrow();
        toReorder.moveSong(0, 2, now());
        playlistRepository.save(toReorder);

        Playlist reloaded = playlistRepository.findById(saved.getId()).orElseThrow();
        assertThat(songIds(reloaded)).containsExactly(
                songs.get(1).getId(), songs.get(2).getId(), songs.get(0).getId());
    }

    @Test
    void persists_a_removal_without_leaving_a_gap() {
        List<Song> songs = catalogSongs(3);
        Playlist playlist = newPlaylist();
        songs.forEach(song -> playlist.addSong(song, now()));
        Playlist saved = playlistRepository.save(playlist);

        Playlist toUpdate = playlistRepository.findById(saved.getId()).orElseThrow();
        toUpdate.removeSong(songs.get(0).getId(), now());
        playlistRepository.save(toUpdate);

        Playlist reloaded = playlistRepository.findById(saved.getId()).orElseThrow();
        assertThat(songIds(reloaded)).containsExactly(songs.get(1).getId(), songs.get(2).getId());
    }

    private List<Song> catalogSongs(int count) {
        return songRepository.search(SongSearchCriteria.all(), new PageQuery(0, count)).content();
    }

    private static Playlist newPlaylist() {
        return Playlist.create(new PlaylistDetails("Tracks test", null, Visibility.PUBLIC),
                new Owner("tracks-tester"), now());
    }

    private static List<SongId> songIds(Playlist playlist) {
        return playlist.entries().stream().map(entry -> entry.song().getId()).toList();
    }

    private static List<SongId> ids(List<Song> songs) {
        return songs.stream().map(Song::getId).toList();
    }

    private static Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }

}
