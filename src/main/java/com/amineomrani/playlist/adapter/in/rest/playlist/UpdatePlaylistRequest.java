package com.amineomrani.playlist.adapter.in.rest.playlist;

import com.amineomrani.playlist.domain.playlist.PlaylistDetails;
import com.amineomrani.playlist.domain.playlist.Visibility;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdatePlaylistRequest(@NotBlank @Size(max = PlaylistDetails.MAX_NAME_LENGTH) String name,

		@Size(max = PlaylistDetails.MAX_DESCRIPTION_LENGTH) String description,

		@NotNull Visibility visibility) {

	PlaylistDetails toDetails() {
		return new PlaylistDetails(name, description, visibility);
	}

}
