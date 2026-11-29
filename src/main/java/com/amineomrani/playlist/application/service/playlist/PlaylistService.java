package com.amineomrani.playlist.application.service.playlist;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import com.amineomrani.playlist.application.port.in.playlist.CreatePlaylistUseCase;
import com.amineomrani.playlist.application.port.in.playlist.DeletePlaylistUseCase;
import com.amineomrani.playlist.application.port.in.playlist.GetPlaylistUseCase;
import com.amineomrani.playlist.application.port.in.playlist.ListPlaylistsUseCase;
import com.amineomrani.playlist.application.port.in.playlist.UpdatePlaylistUseCase;
import com.amineomrani.playlist.application.port.out.PlaylistRepository;
import com.amineomrani.playlist.domain.playlist.Owner;
import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistDetails;
import com.amineomrani.playlist.domain.playlist.PlaylistId;
import com.amineomrani.playlist.domain.playlist.PlaylistSearchCriteria;
import com.amineomrani.playlist.domain.playlist.exception.PlaylistNotFoundException;
import com.amineomrani.playlist.domain.shared.PageQuery;
import com.amineomrani.playlist.domain.shared.PageResult;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PlaylistService implements ListPlaylistsUseCase, GetPlaylistUseCase, CreatePlaylistUseCase,
		UpdatePlaylistUseCase, DeletePlaylistUseCase {

	private final PlaylistRepository playlistRepository;
	private final Clock clock;

	@Override
	public PageResult<Playlist> list(PlaylistSearchCriteria criteria, PageQuery pageQuery) {
		return playlistRepository.search(criteria, pageQuery);
	}

	@Override
	public Playlist getById(PlaylistId id) {
		return load(id);
	}

	@Override
	public Playlist create(PlaylistDetails details, Owner owner) {
		return playlistRepository.save(Playlist.create(details, owner, now()));
	}

	@Override
	public Playlist update(PlaylistId id, PlaylistDetails details) {
		Playlist playlist = load(id);
		playlist.updateDetails(details, now());
		return playlistRepository.save(playlist);
	}

	@Override
	public void delete(PlaylistId id) {
	    Playlist playlist = load(id);
	    playlistRepository.delete(playlist.getId());
	}

	private Playlist load(PlaylistId id) {
		return playlistRepository.findById(id).orElseThrow(() -> new PlaylistNotFoundException(id));
	}

	private Instant now() {
		return clock.instant().truncatedTo(ChronoUnit.MICROS);
	}

}
