package com.amineomrani.playlist.application.service.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.amineomrani.playlist.application.port.out.SongRepository;
import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.catalog.SongFixtures;
import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.catalog.SongNotFoundException;

@ExtendWith(MockitoExtension.class)
public class SongCatalogServiceTest {
	
	@Mock
	private SongRepository songRepository;
	
	@InjectMocks
	private SongCatalogService songCatalogService;
	
	@Test
	public void returns_the_song_when_it_exists() {
		Song song = SongFixtures.aSong();
		
		when(songRepository.findById(song.getId())).thenReturn(Optional.of(song));
		
		assertThat(songCatalogService.getById(song.getId())).isEqualTo(song);
	}
	


    @Test
    void throws_not_found_when_the_song_does_not_exist() {
        SongId unknown = new SongId(UUID.randomUUID());
        
        when(songRepository.findById(unknown)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> songCatalogService.getById(unknown))
                .isInstanceOf(SongNotFoundException.class)
                .hasMessageContaining(unknown.toString());
    }

}
