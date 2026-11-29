package com.amineomrani.playlist.application.port.in.playlist;

import com.amineomrani.playlist.domain.playlist.PlaylistId;

public interface DeletePlaylistUseCase {

	void delete(PlaylistId id);

}
