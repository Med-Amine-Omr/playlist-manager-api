package com.amineomrani.playlist.adapter.out.persistence.playlist;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.amineomrani.playlist.application.port.out.PlaylistRepository;
import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistId;
import com.amineomrani.playlist.domain.playlist.PlaylistSearchCriteria;
import com.amineomrani.playlist.domain.shared.PageQuery;
import com.amineomrani.playlist.domain.shared.PageResult;

import lombok.RequiredArgsConstructor;

@Component
@Transactional
@RequiredArgsConstructor
public class PlaylistPersistenceAdapter implements PlaylistRepository {

	private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.desc("updatedAt"), Sort.Order.asc("id"));

	private final PlaylistJpaRepository playlistJpaRepository;

	@Override
	public Playlist save(Playlist playlist) {
		PlaylistJpaEntity saved = playlistJpaRepository.saveAndFlush(PlaylistPersistenceMapper.toEntity(playlist));
		return PlaylistPersistenceMapper.toDomain(saved);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Playlist> findById(PlaylistId id) {
		return playlistJpaRepository.findById(id.value()).map(PlaylistPersistenceMapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public PageResult<Playlist> search(PlaylistSearchCriteria criteria, PageQuery pageQuery) {
		Page<PlaylistJpaEntity> page = playlistJpaRepository.findAll(PlaylistSpecifications.matching(criteria),
				PageRequest.of(pageQuery.page(), pageQuery.size(), DEFAULT_SORT));

		return new PageResult<>(page.map(PlaylistPersistenceMapper::toDomain).getContent(), page.getNumber(),
				page.getSize(), page.getTotalElements());
	}

	@Override
	public void delete(PlaylistId id) {
		playlistJpaRepository.deleteById(id.value());
	}

}
