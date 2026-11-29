package com.amineomrani.playlist.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.amineomrani.playlist.application.port.out.PlaylistRepository;
import com.amineomrani.playlist.application.port.out.SongRepository;
import com.amineomrani.playlist.application.service.playlist.PlaylistService;
import com.amineomrani.playlist.application.service.playlist.PlaylistTracksService;

@Configuration
public class PlaylistConfig {

	@Bean
	public PlaylistService playlistService(PlaylistRepository playlistRepository, Clock clock) {
		return new PlaylistService(playlistRepository, clock);
	}

	@Bean
	public PlaylistTracksService playlistTracksService(PlaylistRepository playlistRepository,
			SongRepository songRepository, Clock clock) {
		return new PlaylistTracksService(playlistRepository, songRepository, clock);
	}

}
