package com.amineomrani.playlist.adapter.in.rest.playlist;

import java.util.UUID;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.amineomrani.playlist.application.port.in.playlist.AddSongToPlaylistUseCase;
import com.amineomrani.playlist.application.port.in.playlist.MoveSongInPlaylistUseCase;
import com.amineomrani.playlist.application.port.in.playlist.RemoveSongFromPlaylistUseCase;
import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.playlist.PlaylistId;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/playlists/{playlistId}/tracks")
@Tag(name = "Playlist tracks", description = "Add, remove and reorder the tracks of a playlist")
@RequiredArgsConstructor
public class PlaylistTracksController {

	private final AddSongToPlaylistUseCase addSong;
	private final RemoveSongFromPlaylistUseCase removeSong;
	private final MoveSongInPlaylistUseCase moveSong;

	@PostMapping
	@Operation(summary = "Append a song to the playlist", description = "Returns the updated playlist. 409 if the song is already present or the playlist is full.")
	PlaylistDetailResponse add(@PathVariable UUID playlistId, @Valid @RequestBody AddTrackRequest request) {
		return PlaylistDetailResponse.from(addSong.addSong(new PlaylistId(playlistId), new SongId(request.songId())));
	}

	@DeleteMapping("/{songId}")
	@Operation(summary = "Remove a song from the playlist", description = "Returns the updated playlist.")
	PlaylistDetailResponse remove(@PathVariable UUID playlistId, @PathVariable UUID songId) {
		return PlaylistDetailResponse.from(removeSong.removeSong(new PlaylistId(playlistId), new SongId(songId)));
	}

	@PostMapping("/move")
	@Operation(summary = "Move a track to another position", description = "0-based positions. The tracks in between are shifted. Returns the updated playlist.")
	PlaylistDetailResponse move(@PathVariable UUID playlistId, @Valid @RequestBody MoveTrackRequest request) {
		return PlaylistDetailResponse
				.from(moveSong.moveSong(new PlaylistId(playlistId), request.fromPosition(), request.toPosition()));
	}

}
