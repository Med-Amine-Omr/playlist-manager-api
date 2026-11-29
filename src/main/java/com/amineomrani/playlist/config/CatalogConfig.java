package com.amineomrani.playlist.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.amineomrani.playlist.application.port.out.SongRepository;
import com.amineomrani.playlist.application.service.catalog.SongCatalogService;

@Configuration
public class CatalogConfig {

	@Bean
	public SongCatalogService songCatalogService(SongRepository songRepository) {
		return new SongCatalogService(songRepository);
	}

}
