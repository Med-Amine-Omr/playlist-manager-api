package com.amineomrani.playlist.adapter.out.persistence.playlist;

import java.util.List;

import com.amineomrani.playlist.domain.playlist.Owner;
import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistDetails;
import com.amineomrani.playlist.domain.playlist.PlaylistId;

public class PlaylistPersistenceMapper {

	public static PlaylistJpaEntity toEntity(Playlist playlist) {
		return new PlaylistJpaEntity(playlist.getId().value(), playlist.getDetails().name(),
				playlist.getDetails().description(), playlist.getOwner().username(), playlist.getDetails().visibility(),
				playlist.getCreatedAt(), playlist.getUpdatedAt(), playlist.getVersion());
	}

	public static Playlist toDomain(PlaylistJpaEntity entity) {
		return Playlist.restore(new PlaylistId(entity.getId()),
				new PlaylistDetails(entity.getName(), entity.getDescription(), entity.getVisibility()),
				new Owner(entity.getOwner()), entity.getCreatedAt(), entity.getUpdatedAt(), List.of(),
				entity.getVersion());
	}

}
