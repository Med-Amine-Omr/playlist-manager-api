package com.amineomrani.playlist.adapter.in.rest.playlist;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.amineomrani.playlist.TestcontainersConfiguration;
import com.amineomrani.playlist.application.port.out.SongRepository;
import com.amineomrani.playlist.domain.catalog.SongSearchCriteria;
import com.amineomrani.playlist.domain.shared.PageQuery;

import lombok.RequiredArgsConstructor;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class PlaylistTracksControllerIntegrationTest {

	private static final String PLAYLISTS = "/api/v1/playlists";
	private static final String TRACKS = PLAYLISTS + "/{playlistId}/tracks";

	private final MockMvc mockMvc;

	private final SongRepository songRepository;

	@Test
	void adds_moves_and_removes_tracks() throws Exception {
		String playlistId = createPlaylist();
		List<String> songs = catalogSongIds(3);

		for (String songId : songs) {
			addTrack(playlistId, songId).andExpect(status().isOk());
		}

		mockMvc.perform(get(PLAYLISTS + "/{id}", playlistId)).andExpect(status().isOk())
				.andExpect(jsonPath("$.trackCount").value(3))
				.andExpect(jsonPath("$.totalDurationSeconds").value(greaterThan(0)))
				.andExpect(jsonPath("$.tracks[0].position").value(0))
				.andExpect(jsonPath("$.tracks[0].song.id").value(songs.get(0)))
				.andExpect(jsonPath("$.tracks[2].song.id").value(songs.get(2)));

		mockMvc.perform(post(TRACKS + "/move", playlistId).contentType(MediaType.APPLICATION_JSON).content("""
				{"fromPosition": 0, "toPosition": 2}
				""")).andExpect(status().isOk()).andExpect(jsonPath("$.tracks[0].song.id").value(songs.get(1)))
				.andExpect(jsonPath("$.tracks[1].song.id").value(songs.get(2)))
				.andExpect(jsonPath("$.tracks[2].song.id").value(songs.get(0)));

		mockMvc.perform(delete(TRACKS + "/{songId}", playlistId, songs.get(2))).andExpect(status().isOk())
				.andExpect(jsonPath("$.trackCount").value(2)).andExpect(jsonPath("$.tracks[1].position").value(1))
				.andExpect(jsonPath("$.tracks[1].song.id").value(songs.get(0)));
	}

	@Test
	void returns_409_when_adding_a_song_twice() throws Exception {
		String playlistId = createPlaylist();
		String songId = catalogSongIds(1).getFirst();
		addTrack(playlistId, songId).andExpect(status().isOk());

		addTrack(playlistId, songId).andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void returns_404_when_adding_an_unknown_song() throws Exception {
		addTrack(createPlaylist(), UUID.randomUUID().toString()).andExpect(status().isNotFound());
	}

	@Test
	void returns_400_when_moving_out_of_bounds() throws Exception {
		String playlistId = createPlaylist();
		addTrack(playlistId, catalogSongIds(1).getFirst()).andExpect(status().isOk());

		mockMvc.perform(post(TRACKS + "/move", playlistId).contentType(MediaType.APPLICATION_JSON).content("""
				{"fromPosition": 0, "toPosition": 5}
				""")).andExpect(status().isBadRequest());
	}

	@Test
	void returns_400_with_field_error_when_a_position_is_missing() throws Exception {
		mockMvc.perform(post(TRACKS + "/move", createPlaylist()).contentType(MediaType.APPLICATION_JSON).content("""
				{"fromPosition": 0}
				""")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.toPosition").exists());
	}

	private ResultActions addTrack(String playlistId, String songId) throws Exception {
		return mockMvc.perform(post(TRACKS, playlistId).contentType(MediaType.APPLICATION_JSON).content("""
				{"songId": "%s"}
				""".formatted(songId)));
	}

	private String createPlaylist() throws Exception {
		String location = mockMvc.perform(post(PLAYLISTS).contentType(MediaType.APPLICATION_JSON).content("""
				{"name": "Tracks API test", "owner": "tracks-api-tester", "visibility": "PUBLIC"}
				""")).andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");

		return location.substring(location.lastIndexOf('/') + 1);
	}

	private List<String> catalogSongIds(int count) {
		return songRepository.search(SongSearchCriteria.all(), new PageQuery(0, count)).content().stream()
				.map(song -> song.getId().toString()).toList();
	}

}
