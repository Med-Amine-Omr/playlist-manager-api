package com.amineomrani.playlist.domain.catalog;

import java.util.Optional;

public record SongSearchCriteria(String text, Genre genre) {
	
	public SongSearchCriteria {
		text = (text == null || text.isBlank()) ? null : text.strip();
	}
	
	public static SongSearchCriteria all() {
		return new SongSearchCriteria(null, null);
	}
	
	public Optional<String> textFilter() {
        return Optional.ofNullable(text);
    }

    public Optional<Genre> genreFilter() {
        return Optional.ofNullable(genre);
    }

}
