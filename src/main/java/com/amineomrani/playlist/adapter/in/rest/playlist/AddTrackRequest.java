package com.amineomrani.playlist.adapter.in.rest.playlist;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record AddTrackRequest(@NotNull UUID songId) {

}
