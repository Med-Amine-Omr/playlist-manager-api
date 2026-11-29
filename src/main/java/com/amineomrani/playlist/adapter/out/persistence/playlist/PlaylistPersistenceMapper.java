package com.amineomrani.playlist.adapter.out.persistence.playlist;

import java.util.List;
import java.util.Map;

import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.playlist.Owner;
import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistDetails;
import com.amineomrani.playlist.domain.playlist.PlaylistEntry;
import com.amineomrani.playlist.domain.playlist.PlaylistId;

public class PlaylistPersistenceMapper {

	public static PlaylistJpaEntity toEntity(Playlist playlist) {
		List<PlaylistEntryEmbeddable> entries = playlist.entries().stream()
				.map(entry -> new PlaylistEntryEmbeddable(entry.song().getId().value(), entry.addedAt())).toList();

		return new PlaylistJpaEntity(playlist.getId().value(), playlist.getDetails().name(),
				playlist.getDetails().description(), playlist.getOwner().username(), playlist.getDetails().visibility(),
				playlist.getCreatedAt(), playlist.getUpdatedAt(), playlist.getVersion(), entries);
	}

	public static Playlist toDomain(PlaylistJpaEntity entity, Map<SongId, Song> songsById) {
		List<PlaylistEntry> entries = entity.getEntries().stream()
				.map(row -> new PlaylistEntry(requireSong(songsById, row.getSongId()), row.getAddedAt())).toList();

		return Playlist.restore(new PlaylistId(entity.getId()),
				new PlaylistDetails(entity.getName(), entity.getDescription(), entity.getVisibility()),
				new Owner(entity.getOwner()), entity.getCreatedAt(), entity.getUpdatedAt(), entries,
				entity.getVersion());
	}

	private static Song requireSong(Map<SongId, Song> songsById, java.util.UUID songId) {
		Song song = songsById.get(new SongId(songId));
		if (song == null) {
			throw new IllegalStateException("Song " + songId + " referenced by a playlist does not exist");
		}
		return song;
	}

}
