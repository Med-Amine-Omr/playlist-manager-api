package com.amineomrani.playlist.application.port.in.playlist;

import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistId;

public interface MoveSongInPlaylistUseCase {

    Playlist moveSong(PlaylistId playlistId, int fromPosition, int toPosition);

}
