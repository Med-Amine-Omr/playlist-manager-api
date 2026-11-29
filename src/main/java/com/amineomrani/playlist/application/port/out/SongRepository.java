package com.amineomrani.playlist.application.port.out;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.catalog.SongSearchCriteria;
import com.amineomrani.playlist.domain.shared.PageQuery;
import com.amineomrani.playlist.domain.shared.PageResult;

public interface SongRepository {
	
	Optional<Song> findById(SongId id);
	
	PageResult<Song> search(SongSearchCriteria criteria, PageQuery pageQuery);
	
	List<Song> findAllById(Collection<SongId> ids);

}
