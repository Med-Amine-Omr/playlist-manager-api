package com.amineomrani.playlist.application.port.in.playlist;

import com.amineomrani.playlist.domain.playlist.Owner;
import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistDetails;

public interface CreatePlaylistUseCase {
	
	Playlist create(PlaylistDetails details, Owner owner);

}
