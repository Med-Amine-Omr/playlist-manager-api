package com.amineomrani.playlist.adapter.out.persistence.catalog;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.amineomrani.playlist.application.port.out.SongRepository;
import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.catalog.SongSearchCriteria;
import com.amineomrani.playlist.domain.shared.PageQuery;
import com.amineomrani.playlist.domain.shared.PageResult;

import lombok.RequiredArgsConstructor;

@Component
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class SongPersistenceAdapter implements SongRepository {

	private static final Sort DEFAULT_SORT = Sort.by("artist", "title");

	private final SongJpaRepository jpaRepository;

	@Override
	public Optional<Song> findById(SongId id) {
		return jpaRepository.findById(id.value()).map(SongPersistenceMapper::toDomain);
	}

	@Override
	public PageResult<Song> search(SongSearchCriteria criteria, PageQuery pageQuery) {
		PageRequest pageRequest = PageRequest.of(pageQuery.page(), pageQuery.size(), DEFAULT_SORT);

		Page<SongJpaEntity> page = jpaRepository.findAll(SongSpecifications.matching(criteria), pageRequest);

		List<Song> songs = page.map(SongPersistenceMapper::toDomain).getContent();
		return new PageResult<Song>(songs, page.getNumber(), page.getSize(), page.getTotalElements());
	}

	@Override
    public List<Song> findAllById(Collection<SongId> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        
        List<UUID> uuids = ids.stream().map(SongId::value).toList();
        
        return jpaRepository.findAllById(uuids).stream()
                .map(SongPersistenceMapper::toDomain)
                .toList();
    }

}
