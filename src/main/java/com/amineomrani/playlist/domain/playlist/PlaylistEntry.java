package com.amineomrani.playlist.domain.playlist;

import java.time.Instant;

import com.amineomrani.playlist.domain.catalog.Song;
import com.amineomrani.playlist.domain.shared.Guard;

public record PlaylistEntry(Song song, Instant addedAt) {
	
	public PlaylistEntry {
		
        Guard.notNull(song, "song");
        
        Guard.notNull(addedAt, "added at");
    }

}
