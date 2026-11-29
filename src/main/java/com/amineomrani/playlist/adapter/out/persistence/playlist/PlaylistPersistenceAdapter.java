package com.amineomrani.playlist.adapter.out.persistence.playlist;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.amineomrani.playlist.application.port.out.PlaylistRepository;
import com.amineomrani.playlist.application.port.out.SongRepository;
import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.catalog.SongId;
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
	private final SongRepository songRepository;

	@Override
	public Playlist save(Playlist playlist) {
		PlaylistJpaEntity saved = playlistJpaRepository.saveAndFlush(PlaylistPersistenceMapper.toEntity(playlist));
		return toDomain(List.of(saved)).getFirst();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Playlist> findById(PlaylistId id) {
		return playlistJpaRepository.findById(id.value()).map(entity -> toDomain(List.of(entity)).getFirst());
	}

	@Override
	@Transactional(readOnly = true)
	public PageResult<Playlist> search(PlaylistSearchCriteria criteria, PageQuery pageQuery) {
		Page<PlaylistJpaEntity> page = playlistJpaRepository.findAll(PlaylistSpecifications.matching(criteria),
				PageRequest.of(pageQuery.page(), pageQuery.size(), DEFAULT_SORT));

		return new PageResult<>(toDomain(page.getContent()), page.getNumber(), page.getSize(), page.getTotalElements());
	}

	@Override
	public void delete(PlaylistId id) {
		playlistJpaRepository.deleteById(id.value());
	}

	private List<Playlist> toDomain(List<PlaylistJpaEntity> entities) {
		Set<SongId> songIds = entities.stream().flatMap(entity -> entity.getEntries().stream())
				.map(row -> new SongId(row.getSongId())).collect(Collectors.toSet());

		Map<SongId, Song> songsById = songRepository.findAllById(songIds).stream()
				.collect(Collectors.toMap(Song::getId, Function.identity()));

		return entities.stream().map(entity -> PlaylistPersistenceMapper.toDomain(entity, songsById)).toList();
	}

}
