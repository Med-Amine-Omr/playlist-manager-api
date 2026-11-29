package com.amineomrani.playlist.application.port.in.playlist;

import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistSearchCriteria;
import com.amineomrani.playlist.domain.shared.PageQuery;
import com.amineomrani.playlist.domain.shared.PageResult;

public interface ListPlaylistsUseCase {

	PageResult<Playlist> list(PlaylistSearchCriteria criteria, PageQuery pageQuery);

}
