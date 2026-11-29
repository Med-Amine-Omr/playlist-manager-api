package com.amineomrani.playlist.adapter.in.rest.playlist;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import com.amineomrani.playlist.adapter.in.rest.catalog.SongResponse;
import com.amineomrani.playlist.domain.playlist.Playlist;
import com.amineomrani.playlist.domain.playlist.PlaylistEntry;
import com.amineomrani.playlist.domain.playlist.Visibility;

public record PlaylistDetailResponse(
        UUID id,
        String name,
        String description,
        String owner,
        Visibility visibility,
        Instant createdAt,
        Instant updatedAt,
        int trackCount,
        long totalDurationSeconds,
        List<TrackResponse> tracks) {

    public static PlaylistDetailResponse from(Playlist playlist) {
        List<PlaylistEntry> entries = playlist.entries();
        List<TrackResponse> tracks = IntStream.range(0, entries.size())
                .mapToObj(position -> new TrackResponse(
                        position,
                        entries.get(position).addedAt(),
                        SongResponse.from(entries.get(position).song())))
                .toList();

        return new PlaylistDetailResponse(
                playlist.getId().value(),
                playlist.getDetails().name(),
                playlist.getDetails().description(),
                playlist.getOwner().username(),
                playlist.getDetails().visibility(),
                playlist.getCreatedAt(),
                playlist.getUpdatedAt(),
                playlist.trackCount(),
                playlist.totalDuration().toSeconds(),
                tracks);
    }

}
