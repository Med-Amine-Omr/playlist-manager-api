package com.amineomrani.playlist.application.port.in.catalog;

import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.catalog.SongSearchCriteria;
import com.amineomrani.playlist.domain.shared.PageQuery;
import com.amineomrani.playlist.domain.shared.PageResult;

public interface SearchSongsUseCase {

	PageResult<Song> search(SongSearchCriteria criteria, PageQuery pageQuery);

}
