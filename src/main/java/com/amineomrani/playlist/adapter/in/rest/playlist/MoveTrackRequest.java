package com.amineomrani.playlist.adapter.in.rest.playlist;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record MoveTrackRequest(@NotNull @Min(0) Integer fromPosition, @NotNull @Min(0) Integer toPosition) {

}
