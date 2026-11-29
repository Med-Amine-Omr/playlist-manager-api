package com.amineomrani.playlist.adapter.in.rest.playlist;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.MockMvc;

import com.amineomrani.playlist.TestcontainersConfiguration;

import lombok.RequiredArgsConstructor;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class PlaylistControllerIntegrationTest {

	private static final String PLAYLISTS = "/api/v1/playlists";

	private final MockMvc mockMvc;

	@Test
	void creates_a_playlist_and_returns_its_location() throws Exception {
		mockMvc.perform(post(PLAYLISTS).contentType(MediaType.APPLICATION_JSON)
				.content(createBody("Road trip", uniqueOwner(), "PUBLIC"))).andExpect(status().isCreated())
				.andExpect(header().string("Location", containsString("/api/v1/playlists/")))
				.andExpect(jsonPath("$.id").value(notNullValue())).andExpect(jsonPath("$.name").value("Road trip"))
				.andExpect(jsonPath("$.trackCount").value(0)).andExpect(jsonPath("$.totalDurationSeconds").value(0))
				.andExpect(jsonPath("$.createdAt").value(notNullValue()));
	}

	@Test
	void rejects_an_invalid_body_with_field_errors() throws Exception {
		String invalid = """
				{"name": "", "owner": "amine omrani"}
				""";

		mockMvc.perform(post(PLAYLISTS).contentType(MediaType.APPLICATION_JSON).content(invalid))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation failed"))
				.andExpect(jsonPath("$.errors.name").exists()).andExpect(jsonPath("$.errors.owner").exists())
				.andExpect(jsonPath("$.errors.visibility").exists());
	}

	@Test
	void reads_updates_then_deletes_a_playlist() throws Exception {
		String id = createPlaylist("Before", uniqueOwner(), "PUBLIC");

		mockMvc.perform(get(PLAYLISTS + "/{id}", id)).andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Before"));

		mockMvc.perform(put(PLAYLISTS + "/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
				{"name": "After", "visibility": "PRIVATE"}
				""")).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("After"))
				.andExpect(jsonPath("$.visibility").value("PRIVATE"));

		mockMvc.perform(delete(PLAYLISTS + "/{id}", id)).andExpect(status().isNoContent());

		mockMvc.perform(get(PLAYLISTS + "/{id}", id)).andExpect(status().isNotFound());
	}

	@Test
	void filters_the_list_by_owner_and_visibility() throws Exception {
		String owner = uniqueOwner();
		createPlaylist("Public 1", owner, "PUBLIC");
		createPlaylist("Public 2", owner, "PUBLIC");
		createPlaylist("Private", owner, "PRIVATE");

		mockMvc.perform(get(PLAYLISTS).param("owner", owner)).andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(3));

		mockMvc.perform(get(PLAYLISTS).param("owner", owner).param("visibility", "PUBLIC")).andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(2));
	}

	@Test
	void returns_404_when_updating_an_unknown_playlist() throws Exception {
		mockMvc.perform(put(PLAYLISTS + "/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content("""
				{"name": "Ghost", "visibility": "PUBLIC"}
				""")).andExpect(status().isNotFound());
	}

	private String createPlaylist(String name, String owner, String visibility) throws Exception {
		String location = mockMvc
				.perform(post(PLAYLISTS).contentType(MediaType.APPLICATION_JSON)
						.content(createBody(name, owner, visibility)))
				.andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");

		return location.substring(location.lastIndexOf('/') + 1);
	}

	private static String createBody(String name, String owner, String visibility) {
		return """
				{"name": "%s", "description": "Test playlist", "owner": "%s", "visibility": "%s"}
				""".formatted(name, owner, visibility);
	}

	private static String uniqueOwner() {
		return "user-" + UUID.randomUUID().toString().substring(0, 8);
	}

}
