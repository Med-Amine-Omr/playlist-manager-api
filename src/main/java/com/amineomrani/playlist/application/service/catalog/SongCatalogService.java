package com.amineomrani.playlist.application.service.catalog;

import com.amineomrani.playlist.application.port.in.catalog.GetSongUseCase;
import com.amineomrani.playlist.application.port.in.catalog.SearchSongsUseCase;
import com.amineomrani.playlist.application.port.out.SongRepository;
import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.catalog.SongNotFoundException;
import com.amineomrani.playlist.domain.catalog.SongSearchCriteria;
import com.amineomrani.playlist.domain.shared.PageQuery;
import com.amineomrani.playlist.domain.shared.PageResult;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SongCatalogService implements GetSongUseCase, SearchSongsUseCase {
	
	private final SongRepository songRepository;

	@Override
	public Song getById(SongId id) {
		return songRepository.findById(id).orElseThrow(() -> new SongNotFoundException(id));
	}

	@Override
	public PageResult<Song> search(SongSearchCriteria criteria, PageQuery pageQuery) {
		return songRepository.search(criteria, pageQuery);
	}

}
