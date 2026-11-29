package com.amineomrani.playlist.application.port.in.playlist;

import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistDetails;
import com.amineomrani.playlist.domain.playlist.PlaylistId;

public interface UpdatePlaylistUseCase {
	
	Playlist update(PlaylistId id, PlaylistDetails details);

}
