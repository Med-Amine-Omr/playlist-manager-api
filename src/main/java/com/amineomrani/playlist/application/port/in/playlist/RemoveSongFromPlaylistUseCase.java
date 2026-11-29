package com.amineomrani.playlist.application.port.in.playlist;

import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistId;

public interface RemoveSongFromPlaylistUseCase {

	Playlist removeSong(PlaylistId playlistId, SongId songId);

}
