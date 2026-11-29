package com.amineomrani.playlist.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI playlistOpenApi(@Value("${info.app.version}") String version) {
        return new OpenAPI()
                .info(new Info()
                        .title("Playlist Manager API")
                        .version(version)
                        .description("""
                                Music playlist management: catalog, playlists, ordering,
                                shuffle strategies, recommendations, analysis, export
                                and a global music player.""")
                        .contact(new Contact()
                                .name("Mohamed Amine Omrani")));
    }
}
