package com.amineomrani.playlist.config;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
public class CorsIntegrationTest {

	private final MockMvc mockMvc;

	@Test
	void accepts_a_preflight_request_from_the_frontend_origin() throws Exception {
		mockMvc.perform(options("/api/v1/playlists").header("Origin", "http://localhost:4200")
				.header("Access-Control-Request-Method", "POST")).andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"))
				.andExpect(header().string("Access-Control-Expose-Headers", containsString("Location")));
	}

	@Test
	void rejects_a_preflight_request_from_an_unknown_origin() throws Exception {
		mockMvc.perform(options("/api/v1/playlists").header("Origin", "https://evil.example.com")
				.header("Access-Control-Request-Method", "POST")).andExpect(status().isForbidden());
	}

}
