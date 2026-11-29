package com.amineomrani.playlist.application.port.out;

import java.util.Optional;

import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistId;
import com.amineomrani.playlist.domain.playlist.PlaylistSearchCriteria;
import com.amineomrani.playlist.domain.shared.PageQuery;
import com.amineomrani.playlist.domain.shared.PageResult;

public interface PlaylistRepository {
	
	Playlist save(Playlist playlist);

    Optional<Playlist> findById(PlaylistId id);

    PageResult<Playlist> search(PlaylistSearchCriteria criteria, PageQuery pageQuery);

    void delete(PlaylistId id);

}
