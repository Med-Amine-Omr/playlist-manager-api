package com.amineomrani.playlist.adapter.in.rest.playlist;

import java.time.Instant;

import com.amineomrani.playlist.adapter.in.rest.catalog.SongResponse;

public record TrackResponse(int position, Instant addedAt, SongResponse song) {

}
