package com.amineomrani.playlist.application.port.in.catalog;

import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.catalog.SongId;

public interface GetSongUseCase {
	
	Song getById(SongId id);

}
