package com.amineomrani.playlist.adapter.in.rest.playlist;

import java.net.URI;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.amineomrani.playlist.adapter.in.rest.common.PageResponse;
import com.amineomrani.playlist.application.port.in.playlist.CreatePlaylistUseCase;
import com.amineomrani.playlist.application.port.in.playlist.DeletePlaylistUseCase;
import com.amineomrani.playlist.application.port.in.playlist.GetPlaylistUseCase;
import com.amineomrani.playlist.application.port.in.playlist.ListPlaylistsUseCase;
import com.amineomrani.playlist.application.port.in.playlist.UpdatePlaylistUseCase;
import com.amineomrani.playlist.domain.playlist.Owner;
import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistId;
import com.amineomrani.playlist.domain.playlist.PlaylistSearchCriteria;
import com.amineomrani.playlist.domain.playlist.Visibility;
import com.amineomrani.playlist.domain.shared.PageQuery;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/playlists")
@Tag(name = "Playlists", description = "Playlist management")
@RequiredArgsConstructor
public class PlaylistController {

	private final CreatePlaylistUseCase createPlaylist;
	private final GetPlaylistUseCase getPlaylist;
	private final ListPlaylistsUseCase listPlaylists;
	private final UpdatePlaylistUseCase updatePlaylist;
	private final DeletePlaylistUseCase deletePlaylist;

	@PostMapping
	@Operation(summary = "Create a playlist")
	ResponseEntity<PlaylistResponse> create(@Valid @RequestBody CreatePlaylistRequest request) {
		Playlist created = createPlaylist.create(request.toDetails(), new Owner(request.owner()));

		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
				.buildAndExpand(created.getId().value()).toUri();

		return ResponseEntity.created(location).body(PlaylistResponse.from(created));
	}

	@GetMapping
	@Operation(summary = "List playlists", description = "Optional filters on owner and visibility. Most recently updated first.")
	PageResponse<PlaylistResponse> list(@RequestParam(required = false) String owner,
			@RequestParam(required = false) Visibility visibility, @RequestParam(defaultValue = "0") @Min(0) int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(PageQuery.MAX_SIZE) int size) {

		var result = listPlaylists.list(PlaylistSearchCriteria.of(owner, visibility), new PageQuery(page, size));

		return PageResponse.from(result.map(PlaylistResponse::from));
	}

	@GetMapping("/{id}")
    @Operation(summary = "Get a playlist with its ordered tracks")
    PlaylistDetailResponse getById(@PathVariable UUID id) {
        return PlaylistDetailResponse.from(getPlaylist.getById(new PlaylistId(id)));
    }

	@PutMapping("/{id}")
	@Operation(summary = "Update a playlist's details")
	PlaylistResponse update(@PathVariable UUID id, @Valid @RequestBody UpdatePlaylistRequest request) {
		return PlaylistResponse.from(updatePlaylist.update(new PlaylistId(id), request.toDetails()));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Delete a playlist")
	void delete(@PathVariable UUID id) {
		deletePlaylist.delete(new PlaylistId(id));
	}

}
