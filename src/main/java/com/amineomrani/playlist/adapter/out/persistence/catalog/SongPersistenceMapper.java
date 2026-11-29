package com.amineomrani.playlist.adapter.out.persistence.catalog;

import java.time.Duration;
import java.time.Year;

import com.amineomrani.playlist.domain.catalog.Artist;
import com.amineomrani.playlist.domain.catalog.Bpm;
import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.catalog.SongId;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public class SongPersistenceMapper {
	
	public static Song toDomain(SongJpaEntity entity) {
        return new Song(
                new SongId(entity.getId()),
                entity.getTitle(),
                new Artist(entity.getArtist()),
                entity.getAlbum(),
                entity.getGenre(),
                Duration.ofSeconds(entity.getDurationSeconds()),
                new Bpm(entity.getBpm()),
                Year.of(entity.getReleaseYear()));
    }

}
