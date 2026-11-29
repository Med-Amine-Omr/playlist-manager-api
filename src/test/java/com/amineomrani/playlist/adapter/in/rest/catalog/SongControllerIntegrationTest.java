package com.amineomrani.playlist.adapter.in.rest.catalog;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.MockMvc;

import com.amineomrani.playlist.TestcontainersConfiguration;

import lombok.RequiredArgsConstructor;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class SongControllerIntegrationTest {

	private final MockMvc mockMvc;

	@Test
	void searches_songs_by_genre() throws Exception {
		mockMvc.perform(get("/api/v1/songs").param("genre", "JAZZ")).andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(6)).andExpect(jsonPath("$.totalPages").value(1))
				.andExpect(jsonPath("$.content[0].genre").value("JAZZ"))
				.andExpect(jsonPath("$.content[0].durationSeconds").isNumber());
	}

    @Test
    void returns_404_problem_for_an_unknown_song() throws Exception {
        mockMvc.perform(get("/api/v1/songs/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource not found"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void rejects_a_page_size_above_the_maximum() throws Exception {
        mockMvc.perform(get("/api/v1/songs").param("size", "500"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejects_an_unknown_genre() throws Exception {
        mockMvc.perform(get("/api/v1/songs").param("genre", "OPERA"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejects_a_malformed_id() throws Exception {
        mockMvc.perform(get("/api/v1/songs/{id}", "not-a-uuid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void lists_all_genres() throws Exception {
        mockMvc.perform(get("/api/v1/genres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10));
    }

}
