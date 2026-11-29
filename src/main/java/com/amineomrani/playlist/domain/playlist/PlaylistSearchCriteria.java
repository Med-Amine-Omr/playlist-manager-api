package com.amineomrani.playlist.domain.playlist;

import java.util.Optional;

public record PlaylistSearchCriteria(Owner owner, Visibility visibility) {
	
	public static PlaylistSearchCriteria of(String owner, Visibility visibility) {
		Owner parsedOwner = (owner == null || owner.isBlank()) ? null : new Owner(owner);
		
        return new PlaylistSearchCriteria(parsedOwner, visibility);
	}

    public Optional<Owner> ownerFilter() {
        return Optional.ofNullable(owner);
    }

    public Optional<Visibility> visibilityFilter() {
        return Optional.ofNullable(visibility);
    }

}
